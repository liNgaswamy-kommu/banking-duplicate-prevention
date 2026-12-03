package com.banking.controller;

import com.banking.dto.TransferRequest;
import com.banking.dto.TransferResponse;
import com.banking.service.TransferService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public TransferResponse transferMoney(@Valid @RequestBody TransferRequest request) {
        return transferService.transferMoney(request);
    }
}