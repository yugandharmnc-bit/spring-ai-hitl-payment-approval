package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.AgentAnalysis;
import com.example.paymentapproval.domain.AgentAnalysisResult;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRequestInput;
import com.example.paymentapproval.domain.PaymentAnalysisView;
import com.example.paymentapproval.domain.PaymentRiskAssessment;
import com.example.paymentapproval.domain.RiskAssessmentEntity;
import com.example.paymentapproval.domain.PaymentStatus;
import com.example.paymentapproval.domain.PaymentSubmittedEvent;
import com.example.paymentapproval.domain.PaymentView;
import com.example.paymentapproval.domain.WorkflowState;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class PaymentApplicationService{
    private final PaymentRequestRepository payments;private final WorkflowStateRepository workflows;private final AgentAnalysisRepository analyses;
    private final RiskAssessmentRepository risks;private final AuditLogRepository auditLogs;private final PaymentAuditService audit;private final ApplicationEventPublisher events;private final ObjectMapper mapper;
    public PaymentApplicationService(PaymentRequestRepository payments,WorkflowStateRepository workflows,AgentAnalysisRepository analyses,RiskAssessmentRepository risks,AuditLogRepository auditLogs,
            PaymentAuditService audit,ApplicationEventPublisher events,ObjectMapper mapper){this.payments=payments;this.workflows=workflows;this.analyses=analyses;this.risks=risks;this.auditLogs=auditLogs;this.audit=audit;this.events=events;this.mapper=mapper;}
    @Transactional public PaymentView submit(PaymentRequestInput input,String requester){
        PaymentRequest p=payments.saveAndFlush(new PaymentRequest(input,requester));workflows.save(new WorkflowState(p));
        audit.record(p.getId(),requester,"PAYMENT_SUBMITTED",Map.of("amount",p.getAmount(),"currency",p.getCurrency(),"idempotencyKey",p.getIdempotencyKey()));
        events.publishEvent(new PaymentSubmittedEvent(p.getId()));return view(p);
    }
    public PaymentView get(UUID id,String actor,boolean manager){PaymentRequest p=require(id);authorize(p,actor,manager);return view(p);}
    public PaymentAnalysisView analysis(UUID id,String actor,boolean manager){PaymentRequest p=require(id);authorize(p,actor,manager);
        List<AgentAnalysisResult> results=analyses.findByPayment_IdOrderByCreatedAtAsc(id).stream().map(this::toResult).toList();
        PaymentRiskAssessment risk=risks.findFirstByPayment_IdOrderByCreatedAtDesc(id).map(this::toRisk).orElse(null);
        return new PaymentAnalysisView(id,results,risk);}
    public List<com.example.paymentapproval.domain.AuditLog> audit(UUID id,String actor,boolean manager){PaymentRequest p=require(id);authorize(p,actor,manager);return auditLogs.findByPaymentIdOrderByOccurredAtAsc(id);}
    private AgentAnalysisResult toResult(AgentAnalysis a){try{return a.result(mapper);}catch(JsonProcessingException e){throw new IllegalStateException("Cannot read persisted analysis",e);}}
    private PaymentRiskAssessment toRisk(RiskAssessmentEntity e){try{return mapper.readValue(e.getAssessmentJson(),PaymentRiskAssessment.class);}catch(JsonProcessingException ex){throw new IllegalStateException("Cannot read persisted risk assessment",ex);}}
    PaymentRequest require(UUID id){return payments.findById(id).orElseThrow(()->new PaymentNotFoundException(id));}
    static void authorize(PaymentRequest payment,String actor,boolean manager){if(!manager&&!payment.getRequesterUsername().equals(actor))throw new AccessDeniedException("Payment belongs to another employee.");}
    static PaymentView view(PaymentRequest p){return new PaymentView(p.getId(),p.getRequesterUsername(),p.getAmount(),p.getCurrency(),p.getBeneficiaryName(),p.getBeneficiaryReference(),p.getPurpose(),p.getStatus(),p.getCreatedAt(),p.getUpdatedAt());}
    public static class PaymentNotFoundException extends RuntimeException{public PaymentNotFoundException(UUID id){super("Payment not found: "+id);}}
}
