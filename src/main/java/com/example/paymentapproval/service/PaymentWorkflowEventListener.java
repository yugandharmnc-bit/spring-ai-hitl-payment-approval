package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.PaymentSubmittedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PaymentWorkflowEventListener{
    private final PaymentApprovalOrchestrator orchestrator;
    public PaymentWorkflowEventListener(PaymentApprovalOrchestrator orchestrator){this.orchestrator=orchestrator;}
    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public void submitted(PaymentSubmittedEvent event){orchestrator.startAsync(event.paymentId());}
}
