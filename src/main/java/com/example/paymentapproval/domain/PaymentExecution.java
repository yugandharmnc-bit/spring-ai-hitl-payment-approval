package com.example.paymentapproval.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="payment_executions")
public class PaymentExecution {
    public enum ExecutionStatus { IN_PROGRESS, SUCCEEDED, FAILED }
    @Id private UUID id;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id",nullable=false,unique=true) private PaymentRequest payment;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="approval_id",nullable=false,unique=true) private ApprovalRequest approval;
    @Column(name="idempotency_key",nullable=false,unique=true,length=128) private String idempotencyKey;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) private ExecutionStatus status;
    @Column(name="execution_reference",length=80) private String executionReference;
    @Column(name="failure_reason",length=300) private String failureReason;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="completed_at") private Instant completedAt;
    protected PaymentExecution() { }
    public PaymentExecution(PaymentRequest payment,ApprovalRequest approval){id=UUID.randomUUID();this.payment=payment;this.approval=approval;idempotencyKey=payment.getIdempotencyKey();status=ExecutionStatus.IN_PROGRESS;createdAt=Instant.now();}
    public void succeed(String reference){status=ExecutionStatus.SUCCEEDED;executionReference=reference;completedAt=Instant.now();}
    public void fail(String reason){status=ExecutionStatus.FAILED;failureReason=reason;completedAt=Instant.now();}
    public UUID getId(){return id;} public ExecutionStatus getStatus(){return status;} public String getExecutionReference(){return executionReference;} public String getFailureReason(){return failureReason;}
}
