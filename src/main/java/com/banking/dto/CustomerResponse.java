package com.banking.dto;

public record CustomerResponse(
        Long customerId,
        String name,
        String email,
        String phone
) {}
