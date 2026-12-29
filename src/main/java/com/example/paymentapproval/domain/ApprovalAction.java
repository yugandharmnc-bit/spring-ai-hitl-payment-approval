package com.example.paymentapproval.domain;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ApprovalAction(@NotBlank @Size(max=1000) String comments) { }
