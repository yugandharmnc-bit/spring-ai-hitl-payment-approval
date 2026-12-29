package com.example.paymentapproval.domain;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AgentAnalysisResult(@NotBlank String agentName, @NotNull AgentStatus status, @NotBlank String summary,
        @NotNull List<String> findings, @NotNull List<String> riskIndicators, @NotNull List<String> recommendations,
        @DecimalMin("0.0") @DecimalMax("1.0") double confidenceScore, long executionTimeMs, String errorMessage) {
    public enum AgentStatus { COMPLETED, FAILED }
    public AgentAnalysisResult withRuntime(String name, long time) {
        return new AgentAnalysisResult(name, status, summary, findings == null ? List.of() : List.copyOf(findings),
                riskIndicators == null ? List.of() : List.copyOf(riskIndicators), recommendations == null ? List.of() : List.copyOf(recommendations), confidenceScore, time, errorMessage);
    }
    public static AgentAnalysisResult failure(String name, String reason, long time) {
        return new AgentAnalysisResult(name, AgentStatus.FAILED, "Agent analysis could not be completed.", List.of(), List.of(), List.of(), 0, time, reason);
    }
}
