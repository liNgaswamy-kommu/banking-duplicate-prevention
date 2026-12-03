package com.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AccountRequest(
        @NotNull(message = "customer ID is required")
        Long customerId,

        @NotNull(message = "opening balance is required")
        @DecimalMin(value = "0.00", message = "balance cannot be negative")
        @Digits(integer = 17,fraction = 2)
        BigDecimal openingBalance
) {}
