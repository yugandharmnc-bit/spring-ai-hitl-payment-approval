package com.example.paymentapproval.agent;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.paymentapproval.domain.AgentAnalysisResult;
import org.junit.jupiter.api.Test;

class AiOutputGuardrailsTest {
    private final AiOutputGuardrails guardrails=new AiOutputGuardrails();
    @Test void invalidConfidenceIsConvertedToFailedAnalysis(){
        var invalid=new AgentAnalysisResult("model-chosen-name",AgentAnalysisResult.AgentStatus.COMPLETED,"looks fine",java.util.List.of(),java.util.List.of(),java.util.List.of(),1.7,0,null);
        var guarded=guardrails.agent("fraud-detection",invalid,12);
        assertThat(guarded.status()).isEqualTo(AgentAnalysisResult.AgentStatus.FAILED);
        assertThat(guarded.agentName()).isEqualTo("fraud-detection");
    }
    @Test void modelCannotReplaceRuntimeAgentIdentity(){
        var raw=new AgentAnalysisResult("spoofed",AgentAnalysisResult.AgentStatus.COMPLETED,"Review required",java.util.List.of("signal"),java.util.List.of(),java.util.List.of(),.4,999,null);
        assertThat(guardrails.agent("payment-analysis",raw,8).agentName()).isEqualTo("payment-analysis");
    }
}
