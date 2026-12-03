package com.banking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        String transactionReference,
        String status,
        BigDecimal amount,
        Long fromAccountId,
        Long toAccountId,
        LocalDateTime creditedAt
) {}
