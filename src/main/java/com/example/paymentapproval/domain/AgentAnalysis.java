package com.example.paymentapproval.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="agent_analyses")
public class AgentAnalysis {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id",nullable=false) private PaymentRequest payment;
    @Column(name="agent_name",nullable=false,length=80) private String agentName;
    @Column(nullable=false,length=16) private String status;
    @Column(name="result_json",nullable=false,columnDefinition="text") private String resultJson;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected AgentAnalysis() { }
    public AgentAnalysis(PaymentRequest payment,AgentAnalysisResult result,String json){id=UUID.randomUUID();this.payment=payment;agentName=result.agentName();status=result.status().name();resultJson=json;createdAt=Instant.now();}
    public AgentAnalysisResult result(com.fasterxml.jackson.databind.ObjectMapper mapper) throws com.fasterxml.jackson.core.JsonProcessingException { return mapper.readValue(resultJson,AgentAnalysisResult.class); }
}
