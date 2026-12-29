package com.example.paymentapproval.domain;
import java.util.UUID;
public record PaymentSubmittedEvent(UUID paymentId) { }
