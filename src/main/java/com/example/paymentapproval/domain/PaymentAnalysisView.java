package com.example.paymentapproval.domain;

import java.util.List;
import java.util.UUID;
public record PaymentAnalysisView(UUID paymentId,List<AgentAnalysisResult> agentAnalyses,PaymentRiskAssessment riskAssessment){}
