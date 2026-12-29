package com.example.paymentapproval.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="approval_requests")
public class ApprovalRequest {
    @Id private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id",nullable=false) private PaymentRequest payment;
    @Column(name="requested_by",nullable=false,length=120) private String requestedBy;
    @Column(name="requested_at",nullable=false) private Instant requestedAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private ApprovalStatus status;
    @Column(name="risk_assessment_json",nullable=false,columnDefinition="text") private String riskAssessmentJson;
    @Column(name="approval_comments",columnDefinition="text") private String comments;
    @Column(name="approved_by",length=120) private String approvedBy;
    @Column(name="approved_at") private Instant approvedAt;
    @Version private long version;
    protected ApprovalRequest() { }
    public ApprovalRequest(PaymentRequest payment,String riskJson){id=UUID.randomUUID();this.payment=payment;requestedBy=payment.getRequesterUsername();requestedAt=Instant.now();status=ApprovalStatus.PENDING;riskAssessmentJson=riskJson;}
    public void approve(String manager,String comment){status=ApprovalStatus.APPROVED;approvedBy=manager;approvedAt=Instant.now();comments=comment;}
    public void reject(String manager,String comment){status=ApprovalStatus.REJECTED;approvedBy=manager;approvedAt=Instant.now();comments=comment;}
    public void requestInformation(String manager,String comment){status=ApprovalStatus.NEEDS_INFORMATION;comments=comment;}
    public void supersede(){status=ApprovalStatus.SUPERSEDED;}
    public UUID getId(){return id;} public PaymentRequest getPayment(){return payment;} public String getRequestedBy(){return requestedBy;}
    public Instant getRequestedAt(){return requestedAt;} public ApprovalStatus getStatus(){return status;} public String getRiskAssessmentJson(){return riskAssessmentJson;}
    public String getComments(){return comments;} public String getApprovedBy(){return approvedBy;} public Instant getApprovedAt(){return approvedAt;}
}
