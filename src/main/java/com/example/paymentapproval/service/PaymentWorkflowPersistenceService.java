package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.AgentAnalysis;
import com.example.paymentapproval.domain.AgentAnalysisResult;
import com.example.paymentapproval.domain.ApprovalRequest;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRiskAssessment;
import com.example.paymentapproval.domain.PaymentStatus;
import com.example.paymentapproval.domain.RiskAssessmentEntity;
import com.example.paymentapproval.domain.WorkflowState;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentWorkflowPersistenceService{
    private final PaymentRequestRepository payments;private final AgentAnalysisRepository analyses;private final RiskAssessmentRepository risks;
    private final ApprovalRequestRepository approvals;private final WorkflowStateRepository workflows;private final PaymentAuditService audit;private final ObjectMapper mapper;
    public PaymentWorkflowPersistenceService(PaymentRequestRepository payments,AgentAnalysisRepository analyses,RiskAssessmentRepository risks,
            ApprovalRequestRepository approvals,WorkflowStateRepository workflows,PaymentAuditService audit,ObjectMapper mapper){
        this.payments=payments;this.analyses=analyses;this.risks=risks;this.approvals=approvals;this.workflows=workflows;this.audit=audit;this.mapper=mapper;}
    @Transactional public PaymentRequest loadForAnalysis(UUID id){PaymentRequest p=payments.findById(id).orElseThrow();p.status(PaymentStatus.ANALYSING);payments.save(p);workflows.findByPayment_Id(id).transition(PaymentStatus.ANALYSING);audit.record(id,"system","AI_ANALYSIS_STARTED",Map.of());return p;}
    @Transactional public void complete(UUID id,List<AgentAnalysisResult> agentResults,PaymentRiskAssessment assessment){
        PaymentRequest p=payments.findForUpdate(id).orElseThrow();
        agentResults.forEach(r->analyses.save(new AgentAnalysis(p,r,json(r))));
        String riskJson=json(assessment);risks.save(new RiskAssessmentEntity(p,riskJson));
        ApprovalRequest approval=approvals.save(new ApprovalRequest(p,riskJson));
        p.status(PaymentStatus.PENDING_APPROVAL);payments.save(p);workflows.findByPayment_Id(id).transition(PaymentStatus.PENDING_APPROVAL);
        audit.record(id,"system","APPROVAL_REQUEST_CREATED",Map.of("approvalId",approval.getId().toString(),"riskLevel",assessment.overallRiskLevel().name(),"riskScore",assessment.riskScore()));
    }
    @Transactional public void fail(UUID id){
        payments.findForUpdate(id).ifPresent(p->{if(p.getStatus()==com.example.paymentapproval.domain.PaymentStatus.ANALYSING||p.getStatus()==com.example.paymentapproval.domain.PaymentStatus.SUBMITTED){
            p.status(com.example.paymentapproval.domain.PaymentStatus.FAILED);payments.save(p);workflows.findByPayment_Id(id).transition(com.example.paymentapproval.domain.PaymentStatus.FAILED);
            audit.record(id,"system","AI_ANALYSIS_FAILED",Map.of());}});
    }
    private String json(Object value){try{return mapper.writeValueAsString(value);}catch(JsonProcessingException e){throw new IllegalStateException("Cannot serialize workflow data",e);}}
}
