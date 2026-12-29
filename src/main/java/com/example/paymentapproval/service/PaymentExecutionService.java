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
    public PaymentExecutionService(PaymentExecutionRepository executions,WorkflowStateRepository workflows,SimulatedPaymentGateway gateway,PaymentAuditService audit){this.executions=executions;this.workflows=workflows;this.gateway=gateway;this.audit=audit;}
    @Transactional
    public PaymentExecution executeApproved(PaymentRequest payment,ApprovalRequest approval){
        if(approval.getStatus()!=ApprovalStatus.APPROVED||payment.getStatus()!=PaymentStatus.APPROVED)throw new IllegalStateException("Payment execution requires a persisted human approval.");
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
