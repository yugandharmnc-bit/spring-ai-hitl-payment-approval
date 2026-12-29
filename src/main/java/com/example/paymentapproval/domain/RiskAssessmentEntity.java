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

@Entity @Table(name="payment_risk_assessments")
public class RiskAssessmentEntity {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id",nullable=false) private PaymentRequest payment;
    @Column(name="assessment_json",nullable=false,columnDefinition="text") private String assessmentJson;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected RiskAssessmentEntity() { }
    public RiskAssessmentEntity(PaymentRequest payment,String json){id=UUID.randomUUID();this.payment=payment;assessmentJson=json;createdAt=Instant.now();}
    public String getAssessmentJson(){return assessmentJson;}
}
