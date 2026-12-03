package com.banking.dto;

import java.math.BigDecimal;

public record AccountResponse(
        Long accountId,
        String accountNumber,
        Long customerId,
        BigDecimal balance,
        String currency
) {}
