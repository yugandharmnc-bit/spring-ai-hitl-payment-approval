package com.example.paymentapproval.domain;

import java.time.Instant;
import java.util.UUID;
public record ApprovalView(UUID approvalId, UUID paymentId, String requestedBy, Instant requestedAt, ApprovalStatus approvalStatus,
                           PaymentRiskAssessment riskAssessment, String approvalComments, String approvedBy, Instant approvedAt) { }
