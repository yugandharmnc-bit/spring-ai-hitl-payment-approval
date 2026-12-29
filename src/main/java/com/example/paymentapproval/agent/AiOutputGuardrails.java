package com.example.paymentapproval.agent;

import com.example.paymentapproval.domain.AgentAnalysisResult;
import com.example.paymentapproval.domain.PaymentRiskAssessment;
import java.util.List;
import org.springframework.stereotype.Component;

/** Validates and bounds model output before it can be stored or passed to another agent. */
@Component
public class AiOutputGuardrails {
    private static final int MAX_ITEMS=12;
    private static final int MAX_ITEM_LENGTH=600;
    private static final int MAX_SUMMARY_LENGTH=2000;

    public AgentAnalysisResult agent(String expectedAgent,AgentAnalysisResult raw,long elapsedMs){
        if(raw==null||raw.status()!=AgentAnalysisResult.AgentStatus.COMPLETED||blank(raw.summary())||raw.summary().length()>MAX_SUMMARY_LENGTH
                ||!Double.isFinite(raw.confidenceScore())||raw.confidenceScore()<0||raw.confidenceScore()>1)
            return AgentAnalysisResult.failure(expectedAgent,"Model output failed structured response validation.",elapsedMs);
        try{
            return new AgentAnalysisResult(expectedAgent,AgentAnalysisResult.AgentStatus.COMPLETED,raw.summary(),bounded(raw.findings()),
                    bounded(raw.riskIndicators()),bounded(raw.recommendations()),raw.confidenceScore(),elapsedMs,null);
        }catch(IllegalArgumentException invalid){return AgentAnalysisResult.failure(expectedAgent,"Model output exceeded allowed response limits.",elapsedMs);}
    }

    public PaymentRiskAssessment risk(PaymentRiskAssessment raw){
        if(raw==null||raw.overallRiskLevel()==null||raw.riskScore()<0||raw.riskScore()>100)
            throw new IllegalArgumentException("Risk response failed validation");
        return new PaymentRiskAssessment(raw.overallRiskLevel(),raw.riskScore(),bounded(raw.identifiedRisks()),bounded(raw.recommendations()),bounded(raw.missingInformation()));
    }

    private static List<String> bounded(List<String> values){
        if(values==null)return List.of();
        if(values.size()>MAX_ITEMS)throw new IllegalArgumentException("Too many model response items");
        return values.stream().map(value->{
            if(value==null)throw new IllegalArgumentException("Null model response item");
            String clean=value.strip();
            if(clean.length()>MAX_ITEM_LENGTH)throw new IllegalArgumentException("Model response item too long");
            return clean;
        }).filter(value->!value.isBlank()).toList();
    }
    private static boolean blank(String value){return value==null||value.isBlank();}
}
