package com.example.paymentapproval.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Append-only audit event. There are intentionally no setters or update operations. */
@Entity @Table(name="payment_audit_log")
public class AuditLog {
    @Id private UUID id;
    @Column(name="payment_id",nullable=false) private UUID paymentId;
    @Column(nullable=false,length=120) private String actor;
    @Column(nullable=false,length=80) private String event;
    @Column(name="details_json",nullable=false,columnDefinition="text") private String detailsJson;
    @Column(name="occurred_at",nullable=false) private Instant occurredAt;
    protected AuditLog() { }
    public AuditLog(UUID paymentId,String actor,String event,String detailsJson){id=UUID.randomUUID();this.paymentId=paymentId;this.actor=actor;this.event=event;this.detailsJson=detailsJson;occurredAt=Instant.now();}
    public UUID getId(){return id;} public UUID getPaymentId(){return paymentId;} public String getActor(){return actor;}
    public String getEvent(){return event;} public String getDetailsJson(){return detailsJson;} public Instant getOccurredAt(){return occurredAt;}
}
