package com.example.paymentapproval.service;

import com.example.paymentapproval.domain.AgentAnalysisResult;
import com.example.paymentapproval.domain.PaymentRequest;
import com.example.paymentapproval.domain.PaymentRiskAssessment;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Adds deterministic risk floors; the result remains advisory and never approves a payment. */
@Component
public class DeterministicPaymentRiskPolicy {
    private final BigDecimal highValueThreshold;
    public DeterministicPaymentRiskPolicy(@Value("${payment.approval.high-value-threshold:100000}") BigDecimal highValueThreshold){this.highValueThreshold=highValueThreshold;}
    public PaymentRiskAssessment apply(PaymentRequest payment,List<AgentAnalysisResult> analyses,PaymentRiskAssessment advisory){
        int floor=0;List<String> risks=new ArrayList<>(advisory.identifiedRisks());
        if(analyses.stream().anyMatch(a->a.status()!=AgentAnalysisResult.AgentStatus.COMPLETED)){
            floor=Math.max(floor,75);risks.add("At least one AI specialist was unavailable; manual review is required.");
        }
        if(payment.getAmount().compareTo(highValueThreshold)>=0){
            floor=Math.max(floor,70);risks.add("Amount meets the configured high-value review threshold.");
        }
        int score=Math.max(Math.max(advisory.riskScore(),floor),scoreFloor(advisory.overallRiskLevel()));
        PaymentRiskAssessment.RiskLevel level=max(advisory.overallRiskLevel(),levelFor(score));
        return new PaymentRiskAssessment(level,score,risks.stream().distinct().toList(),advisory.recommendations(),advisory.missingInformation());
    }
    private static PaymentRiskAssessment.RiskLevel levelFor(int score){
        if(score>=75)return PaymentRiskAssessment.RiskLevel.CRITICAL;
        if(score>=50)return PaymentRiskAssessment.RiskLevel.HIGH;
        if(score>=25)return PaymentRiskAssessment.RiskLevel.MEDIUM;
        return PaymentRiskAssessment.RiskLevel.LOW;
    }
    private static int scoreFloor(PaymentRiskAssessment.RiskLevel level){return switch(level){case LOW->0;case MEDIUM->25;case HIGH->50;case CRITICAL->75;};}
    private static PaymentRiskAssessment.RiskLevel max(PaymentRiskAssessment.RiskLevel a,PaymentRiskAssessment.RiskLevel b){
        return a.ordinal()>=b.ordinal()?a:b;
    }
}
