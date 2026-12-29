package com.example.paymentapproval.service;

import com.example.paymentapproval.agent.ComplianceAgent;
import com.example.paymentapproval.agent.FraudDetectionAgent;
import com.example.paymentapproval.agent.PaymentAnalysisAgent;
import com.example.paymentapproval.agent.RiskAssessmentAgent;
import com.example.paymentapproval.config.PaymentWorkflowProperties;
import com.example.paymentapproval.domain.AgentAnalysisResult;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRiskAssessment;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class PaymentApprovalOrchestrator{
    private static final Logger log=LoggerFactory.getLogger(PaymentApprovalOrchestrator.class);
    private final PaymentRequestRepository payments;private final PaymentWorkflowPersistenceService persistence;
    private final PaymentAnalysisAgent paymentAgent;private final FraudDetectionAgent fraudAgent;private final ComplianceAgent complianceAgent;private final RiskAssessmentAgent riskAgent;
    private final DeterministicPaymentRiskPolicy riskPolicy;
    private final Executor executor;private final PaymentWorkflowProperties properties;
    public PaymentApprovalOrchestrator(PaymentRequestRepository payments,PaymentWorkflowPersistenceService persistence,PaymentAnalysisAgent paymentAgent,
            FraudDetectionAgent fraudAgent,ComplianceAgent complianceAgent,RiskAssessmentAgent riskAgent,DeterministicPaymentRiskPolicy riskPolicy,
            @Qualifier("paymentAgentExecutor") Executor executor,PaymentWorkflowProperties properties){
        this.payments=payments;this.persistence=persistence;this.paymentAgent=paymentAgent;this.fraudAgent=fraudAgent;this.complianceAgent=complianceAgent;this.riskAgent=riskAgent;this.riskPolicy=riskPolicy;this.executor=executor;this.properties=properties;}
    public void startAsync(UUID id){try{CompletableFuture.runAsync(()->analyze(id),executor);}catch(RejectedExecutionException ex){log.error("payment={} analysis task rejected by executor",id);}}
    private void analyze(UUID id){
        try{
            PaymentRequest payment=persistence.loadForAnalysis(id);
            log.info("payment={} starting three parallel specialist analyses",id);
            List<CompletableFuture<AgentAnalysisResult>> tasks=List.of(run(payment,paymentAgent::analyze,"payment-analysis"),run(payment,fraudAgent::analyze,"fraud-detection"),run(payment,complianceAgent::analyze,"compliance"));
            CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new)).thenRunAsync(()->{
                try{
                    List<AgentAnalysisResult> findings=tasks.stream().map(CompletableFuture::join).toList();
                    PaymentRiskAssessment fallback=new PaymentRiskAssessment(PaymentRiskAssessment.RiskLevel.HIGH,75,
                            List.of("Risk assessment model unavailable or timed out; human review is required."),List.of("Review all findings manually."),List.of());
                    PaymentRiskAssessment risk=CompletableFuture.supplyAsync(()->riskAgent.assess(payment,findings),executor)
                            .completeOnTimeout(fallback,properties.getAgentTimeoutSeconds(),TimeUnit.SECONDS).exceptionally(ex->fallback).join();
                    risk=riskPolicy.apply(payment,findings,risk);
                    persistence.complete(id,findings,risk);
                    log.info("payment={} analysis complete; approval state is pending human action risk={} score={}",id,risk.overallRiskLevel(),risk.riskScore());
                }catch(RuntimeException failure){log.error("payment={} workflow analysis failed",id,failure);persistence.fail(id);}
            },executor).exceptionally(ex->{log.error("payment={} workflow continuation failed",id,ex);persistence.fail(id);return null;});
        }catch(RuntimeException failure){log.error("payment={} workflow analysis failed before agent launch",id,failure);persistence.fail(id);}
    }
    private CompletableFuture<AgentAnalysisResult> run(PaymentRequest payment,java.util.function.Function<PaymentRequest,AgentAnalysisResult> call,String name){
        try{return CompletableFuture.supplyAsync(()->call.apply(payment),executor)
                .completeOnTimeout(AgentAnalysisResult.failure(name,"Agent timeout after "+properties.getAgentTimeoutSeconds()+" seconds.",properties.getAgentTimeoutSeconds()*1000),properties.getAgentTimeoutSeconds(),TimeUnit.SECONDS)
                .exceptionally(ex->AgentAnalysisResult.failure(name,"Agent call failed ("+ex.getClass().getSimpleName()+").",0));}
        catch(RejectedExecutionException ex){return CompletableFuture.completedFuture(AgentAnalysisResult.failure(name,"Agent not started because executor is at capacity.",0));}
    }
}
