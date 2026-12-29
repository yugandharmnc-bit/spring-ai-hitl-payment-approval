package com.example.paymentapproval.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.paymentapproval.domain.ApprovalRequest;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRequestInput;
import com.example.paymentapproval.domain.PaymentStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PaymentExecutionServiceTest{
    @Test void refusesToExecuteWithoutPersistedApproval(){
        var payment=new PaymentRequest(new PaymentRequestInput(new BigDecimal("10.00"),"USD","Vendor","BEN-001","Invoice payment","INV-1","key-1"),"employee");
        var pending=new ApprovalRequest(payment,"{}");
        var executions=mock(PaymentExecutionRepository.class);var workflows=mock(WorkflowStateRepository.class);
        var gateway=mock(SimulatedPaymentGateway.class);var audit=mock(PaymentAuditService.class);
        var service=new PaymentExecutionService(executions,workflows,gateway,audit);
        assertThatThrownBy(()->service.executeApproved(payment,pending)).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(executions,gateway,audit);
    }
    @Test void paymentDefaultsToSubmitted(){
        var payment=new PaymentRequest(new PaymentRequestInput(new BigDecimal("10.00"),"USD","Vendor","BEN-001","Invoice payment","INV-1","key-2"),"employee");
        org.assertj.core.api.Assertions.assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUBMITTED);
    }
}
