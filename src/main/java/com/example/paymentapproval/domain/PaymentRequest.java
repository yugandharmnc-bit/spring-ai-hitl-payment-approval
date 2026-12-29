package com.example.paymentapproval.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="payment_requests")
public class PaymentRequest {
    @Id private UUID id;
    @Column(name="requester_username",nullable=false,length=120) private String requesterUsername;
    @Column(nullable=false,precision=15,scale=2) private BigDecimal amount;
    @Column(nullable=false,length=3) private String currency;
    @Column(name="beneficiary_name",nullable=false,length=160) private String beneficiaryName;
    @Column(name="beneficiary_reference",nullable=false,length=160) private String beneficiaryReference;
    @Column(nullable=false,length=2000) private String purpose;
    @Column(name="compliance_information",columnDefinition="text") private String complianceInformation;
    @Column(name="idempotency_key",nullable=false,unique=true,length=128) private String idempotencyKey;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=32) private PaymentStatus status;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Version private long version;
    protected PaymentRequest() { }
    public PaymentRequest(PaymentRequestInput input,String requester) {
        id=UUID.randomUUID(); requesterUsername=requester; amount=input.amount(); currency=input.currency(); beneficiaryName=input.beneficiaryName();
        beneficiaryReference=input.beneficiaryReference(); purpose=input.purpose(); complianceInformation=input.complianceInformation();
        idempotencyKey=input.idempotencyKey(); status=PaymentStatus.SUBMITTED; createdAt=Instant.now(); updatedAt=createdAt;
    }
    public void status(PaymentStatus next) { status=next; updatedAt=Instant.now(); }
    public void appendInformation(String info) { complianceInformation=(complianceInformation==null?"":complianceInformation+"\n")+"Additional requester information: "+info; updatedAt=Instant.now(); }
    public UUID getId(){return id;} public String getRequesterUsername(){return requesterUsername;} public BigDecimal getAmount(){return amount;}
    public String getCurrency(){return currency;} public String getBeneficiaryName(){return beneficiaryName;} public String getBeneficiaryReference(){return beneficiaryReference;}
    public String getPurpose(){return purpose;} public String getComplianceInformation(){return complianceInformation;} public String getIdempotencyKey(){return idempotencyKey;}
    public PaymentStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
