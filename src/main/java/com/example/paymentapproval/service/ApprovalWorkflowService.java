package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.AdditionalInformation;
import com.example.paymentapproval.domain.ApprovalAction;
import com.example.paymentapproval.domain.ApprovalRequest;
import com.example.paymentapproval.domain.ApprovalStatus;
import com.example.paymentapproval.domain.ApprovalView;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRiskAssessment;
import com.example.paymentapproval.domain.PaymentStatus;
import com.example.paymentapproval.domain.PaymentSubmittedEvent;
import com.example.paymentapproval.domain.PaymentView;
import com.example.paymentapproval.service.PaymentApplicationService.PaymentNotFoundException;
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
public class ApprovalWorkflowService{
    private final ApprovalRequestRepository approvals;private final PaymentRequestRepository payments;private final WorkflowStateRepository workflows;
    private final PaymentExecutionService execution;private final PaymentAuditService audit;private final ApplicationEventPublisher events;private final ObjectMapper mapper;
    public ApprovalWorkflowService(ApprovalRequestRepository approvals,PaymentRequestRepository payments,WorkflowStateRepository workflows,PaymentExecutionService execution,
            PaymentAuditService audit,ApplicationEventPublisher events,ObjectMapper mapper){this.approvals=approvals;this.payments=payments;this.workflows=workflows;this.execution=execution;this.audit=audit;this.events=events;this.mapper=mapper;}
    public List<ApprovalView> pending(){return approvals.findByStatusOrderByRequestedAtAsc(ApprovalStatus.PENDING).stream().map(this::view).toList();}
    @Transactional public PaymentView approve(UUID id,String manager,String comments){
        ApprovalRequest a=requireForUpdate(id);PaymentRequest p=a.getPayment();ensureDifferentApprover(a,manager);ensurePending(a,p);
        if(comments==null||comments.isBlank())throw new WorkflowConflictException("Approval comments are required.");
        a.approve(manager,comments);p.status(PaymentStatus.APPROVED);payments.save(p);approvals.save(a);workflows.findByPayment_Id(p.getId()).transition(PaymentStatus.APPROVED);
        audit.record(p.getId(),manager,"PAYMENT_APPROVED",Map.of("approvalId",id.toString(),"comments",comments));
        execution.executeApproved(p.getId(),a.getId());return PaymentApplicationService.view(p);
    }
    @Transactional public PaymentView reject(UUID id,String manager,String comments){
        ApprovalRequest a=requireForUpdate(id);PaymentRequest p=a.getPayment();ensureDifferentApprover(a,manager);ensurePending(a,p);
        if(comments==null||comments.isBlank())throw new WorkflowConflictException("Rejection comments are required.");
        a.reject(manager,comments);p.status(PaymentStatus.REJECTED);payments.save(p);approvals.save(a);workflows.findByPayment_Id(p.getId()).transition(PaymentStatus.REJECTED);
        audit.record(p.getId(),manager,"PAYMENT_REJECTED",Map.of("approvalId",id.toString(),"comments",comments));return PaymentApplicationService.view(p);
    }
    @Transactional public PaymentView requestInformation(UUID id,String manager,String comments){
        ApprovalRequest a=requireForUpdate(id);PaymentRequest p=a.getPayment();ensureDifferentApprover(a,manager);ensurePending(a,p);
        if(comments==null||comments.isBlank())throw new WorkflowConflictException("Information request details are required.");
        a.requestInformation(manager,comments);p.status(PaymentStatus.NEEDS_MORE_INFORMATION);payments.save(p);approvals.save(a);workflows.findByPayment_Id(p.getId()).transition(PaymentStatus.NEEDS_MORE_INFORMATION);
        audit.record(p.getId(),manager,"MORE_INFORMATION_REQUESTED",Map.of("approvalId",id.toString(),"comments",comments));return PaymentApplicationService.view(p);
    }
    @Transactional public PaymentView resume(UUID paymentId,String actor,AdditionalInformation input){
        PaymentRequest p=payments.findForUpdate(paymentId).orElseThrow(()->new PaymentNotFoundException(paymentId));
        if(!p.getRequesterUsername().equals(actor))throw new AccessDeniedException("Only the original requester can provide requested information.");
        if(p.getStatus()!=PaymentStatus.NEEDS_MORE_INFORMATION)throw new WorkflowConflictException("Payment is not waiting for additional information.");
        ApprovalRequest old=approvals.findFirstByPayment_IdAndStatusOrderByRequestedAtDesc(paymentId,ApprovalStatus.NEEDS_INFORMATION)
                .orElseThrow(()->new WorkflowConflictException("No information request is pending."));
        old.supersede();approvals.save(old);p.appendInformation(input.information());p.status(PaymentStatus.ANALYSING);payments.save(p);
        workflows.findByPayment_Id(paymentId).transition(PaymentStatus.ANALYSING);audit.record(paymentId,actor,"PAYMENT_RESUMED_WITH_INFORMATION",Map.of());
        events.publishEvent(new PaymentSubmittedEvent(paymentId));return PaymentApplicationService.view(p);
    }
    private ApprovalRequest requireForUpdate(UUID id){return approvals.findForUpdate(id).orElseThrow(()->new ApprovalNotFoundException(id));}
    private static void ensurePending(ApprovalRequest a,PaymentRequest p){if(a.getStatus()!=ApprovalStatus.PENDING||p.getStatus()!=PaymentStatus.PENDING_APPROVAL)throw new WorkflowConflictException("Approval is no longer pending.");}
    private static void ensureDifferentApprover(ApprovalRequest a,String manager){if(a.getRequestedBy().equalsIgnoreCase(manager))throw new AccessDeniedException("The requester cannot approve or decide their own payment.");}
    private ApprovalView view(ApprovalRequest a){try{return new ApprovalView(a.getId(),a.getPayment().getId(),a.getRequestedBy(),a.getRequestedAt(),a.getStatus(),mapper.readValue(a.getRiskAssessmentJson(),PaymentRiskAssessment.class),a.getComments(),a.getApprovedBy(),a.getApprovedAt());}
        catch(JsonProcessingException e){throw new IllegalStateException("Cannot read approval risk assessment",e);}}
    public static class ApprovalNotFoundException extends RuntimeException{public ApprovalNotFoundException(UUID id){super("Approval request not found: "+id);}}
    public static class WorkflowConflictException extends RuntimeException{public WorkflowConflictException(String message){super(message);}}
}
