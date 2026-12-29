package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.ApprovalRequest;
import com.example.paymentapproval.domain.ApprovalStatus;
import com.example.paymentapproval.domain.PaymentExecution;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentStatus;
import com.example.paymentapproval.domain.WorkflowState;
import jakarta.transaction.Transactional;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PaymentExecutionService{
    private final PaymentExecutionRepository executions;private final WorkflowStateRepository workflows;private final SimulatedPaymentGateway gateway;private final PaymentAuditService audit;
    private final PaymentRequestRepository payments;private final ApprovalRequestRepository approvals;
    public PaymentExecutionService(PaymentExecutionRepository executions,WorkflowStateRepository workflows,SimulatedPaymentGateway gateway,PaymentAuditService audit,
            PaymentRequestRepository payments,ApprovalRequestRepository approvals){this.executions=executions;this.workflows=workflows;this.gateway=gateway;this.audit=audit;this.payments=payments;this.approvals=approvals;}
    @Transactional
    public PaymentExecution executeApproved(java.util.UUID paymentId,java.util.UUID approvalId){
        PaymentRequest payment=payments.findForUpdate(paymentId).orElseThrow(()->new IllegalStateException("Payment no longer exists."));
        ApprovalRequest approval=approvals.findForUpdate(approvalId).orElseThrow(()->new IllegalStateException("Approval record no longer exists."));
        if(!approval.getPayment().getId().equals(payment.getId())||approval.getStatus()!=ApprovalStatus.APPROVED||payment.getStatus()!=PaymentStatus.APPROVED
                ||approval.getApprovedBy()==null||approval.getApprovedBy().isBlank()||approval.getApprovedAt()==null
                ||approval.getApprovedBy().equalsIgnoreCase(payment.getRequesterUsername()))
            throw new IllegalStateException("Payment execution requires a valid, persisted approval from a different human manager.");
        var prior=executions.findByIdempotencyKey(payment.getIdempotencyKey());
        if(prior.isPresent())return prior.get();
        PaymentExecution execution=executions.saveAndFlush(new PaymentExecution(payment,approval));
        try{
            String ref=gateway.transfer(payment);execution.succeed(ref);payment.status(PaymentStatus.EXECUTED);
            WorkflowState state=workflows.findByPayment_Id(payment.getId());state.transition(PaymentStatus.EXECUTED);
            audit.record(payment.getId(),approval.getApprovedBy(),"PAYMENT_EXECUTED",Map.of("executionReference",ref,"mode","simulated"));
        }catch(RuntimeException failure){execution.fail("Simulated gateway failure");payment.status(PaymentStatus.FAILED);
            WorkflowState state=workflows.findByPayment_Id(payment.getId());state.transition(PaymentStatus.FAILED);
            audit.record(payment.getId(),approval.getApprovedBy(),"PAYMENT_EXECUTION_FAILED",Map.of("reason","simulated gateway failure"));}
        return execution;
    }
}
