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
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="payment_workflow_states")
public class WorkflowState {
    @Id private UUID id;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id",nullable=false,unique=true) private PaymentRequest payment;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=32) private PaymentStatus state;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Version private long version;
    protected WorkflowState() { }
    public WorkflowState(PaymentRequest payment){id=UUID.randomUUID();this.payment=payment;state=payment.getStatus();updatedAt=Instant.now();}
    public void transition(PaymentStatus state){this.state=state;updatedAt=Instant.now();}
}
