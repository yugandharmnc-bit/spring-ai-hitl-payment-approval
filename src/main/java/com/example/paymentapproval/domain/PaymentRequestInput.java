package com.example.paymentapproval.domain;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PaymentRequestInput(@NotNull @DecimalMin(value="0.01") @DecimalMax(value="10000000") BigDecimal amount,
        @NotBlank @Pattern(regexp="[A-Z]{3}") String currency,
        @NotBlank @Size(max=160) String beneficiaryName,
        @NotBlank @Size(max=160) String beneficiaryReference,
        @NotBlank @Size(max=2000) String purpose,
        @Size(max=4000) String complianceInformation,
        @NotBlank @Size(max=128) String idempotencyKey) { }
