package com.example.paymentapproval.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
public record PaymentView(UUID paymentId, String requestedBy, BigDecimal amount, String currency, String beneficiaryName,
                          String beneficiaryReference, String purpose, PaymentStatus status, Instant createdAt, Instant updatedAt) { }
