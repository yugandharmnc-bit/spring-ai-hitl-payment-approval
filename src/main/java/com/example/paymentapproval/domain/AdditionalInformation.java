package com.example.paymentapproval.domain;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record AdditionalInformation(@NotBlank @Size(max=4000) String information) { }
