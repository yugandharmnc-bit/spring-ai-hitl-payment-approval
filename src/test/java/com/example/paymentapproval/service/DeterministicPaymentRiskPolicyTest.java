package com.example.paymentapproval.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.paymentapproval.domain.AgentAnalysisResult;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRequestInput;
import com.example.paymentapproval.domain.PaymentRiskAssessment;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class DeterministicPaymentRiskPolicyTest {
    private final DeterministicPaymentRiskPolicy policy=new DeterministicPaymentRiskPolicy(new BigDecimal("100000"));
    @Test void failedAgentAppliesDeterministicRiskFloor(){
        var payment=new PaymentRequest(new PaymentRequestInput(new BigDecimal("25"),"USD","Vendor","BEN-004","Invoice","INV-4","risk-1"),"employee");
        var failed=AgentAnalysisResult.failure("fraud-detection","unavailable",1);
        var advisory=new PaymentRiskAssessment(PaymentRiskAssessment.RiskLevel.LOW,5,List.of(),List.of(),List.of());
        var result=policy.apply(payment,List.of(failed),advisory);
        assertThat(result.riskScore()).isGreaterThanOrEqualTo(75);
        assertThat(result.overallRiskLevel()).isEqualTo(PaymentRiskAssessment.RiskLevel.CRITICAL);
    }
}
