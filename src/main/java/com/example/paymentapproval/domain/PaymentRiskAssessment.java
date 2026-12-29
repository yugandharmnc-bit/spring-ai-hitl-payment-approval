package com.example.paymentapproval.domain;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PaymentRiskAssessment(@NotNull RiskLevel overallRiskLevel, @Min(0) @Max(100) int riskScore,
        @NotNull List<String> identifiedRisks, @NotNull List<String> recommendations, @NotNull List<String> missingInformation) {
    public enum RiskLevel { LOW, MEDIUM, HIGH, CRITICAL }
    public PaymentRiskAssessment safeCopy() {
        return new PaymentRiskAssessment(overallRiskLevel, riskScore, safe(identifiedRisks), safe(recommendations), safe(missingInformation));
    }
    private static List<String> safe(List<String> x) { return x == null ? List.of() : List.copyOf(x); }
}
