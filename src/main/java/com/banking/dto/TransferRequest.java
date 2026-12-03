package com.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "source account is required")
        Long fromAccountId,

        @NotNull(message = "destination account is required")
        Long toAccountId,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount should be greater than 0")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount
) {}
