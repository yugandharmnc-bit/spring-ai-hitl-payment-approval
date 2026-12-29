package com.example.paymentapproval.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.paymentapproval.domain.ApprovalRequest;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRequestInput;
import com.example.paymentapproval.domain.PaymentStatus;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class ApprovalWorkflowServiceTest{
    @Test void requesterCannotApproveTheirOwnPayment(){
        var payment=new PaymentRequest(new PaymentRequestInput(new BigDecimal("50"),"USD","Vendor","BEN-002","Invoice","INV-2","key-3"),"employee");
        payment.status(PaymentStatus.PENDING_APPROVAL);var approval=new ApprovalRequest(payment,"{}");
        var approvals=mock(ApprovalRequestRepository.class);when(approvals.findForUpdate(approval.getId())).thenReturn(Optional.of(approval));
        var service=new ApprovalWorkflowService(approvals,mock(PaymentRequestRepository.class),mock(WorkflowStateRepository.class),
                mock(PaymentExecutionService.class),mock(PaymentAuditService.class),mock(org.springframework.context.ApplicationEventPublisher.class),new com.fasterxml.jackson.databind.ObjectMapper());
        assertThatThrownBy(()->service.approve(approval.getId(),"employee","Looks good")).isInstanceOf(AccessDeniedException.class);
    }
}
