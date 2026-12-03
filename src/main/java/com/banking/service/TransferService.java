package com.banking.service;

import com.banking.dto.TransferRequest;
import com.banking.dto.TransferResponse;

import com.banking.entity.Account;
import com.banking.entity.Transfer;

import com.banking.enums.TransferStatus;

import com.banking.repository.AccountRepository;
import com.banking.repository.TransferRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public TransferService(
            AccountRepository accountRepository,
            TransferRepository transferRepository) {

        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse transferMoney(TransferRequest request) {

        Long fromId = request.fromAccountId();
        Long toId = request.toAccountId();

        BigDecimal amount = request.amount();

        // 1. Validate accounts are different

        if (fromId.equals(toId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Source and destination accounts must be different"
            );
        }

        // 2. Validate amount

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer amount must be positive"
            );
        }

        // 3. Lock both accounts in ascending ID order.
        // This helps avoid deadlocks when two transfers
        // attempt to lock the same pair of accounts.

        Account firstAccount;
        Account secondAccount;

        if (fromId < toId) {

            firstAccount = findAccountForUpdate(fromId);
            secondAccount = findAccountForUpdate(toId);

        } else {

            firstAccount = findAccountForUpdate(toId);
            secondAccount = findAccountForUpdate(fromId);
        }

        // 4. Identify source and destination

        Account source =
                fromId.equals(firstAccount.getAccountId())
                        ? firstAccount
                        : secondAccount;

        Account destination =
                toId.equals(firstAccount.getAccountId())
                        ? firstAccount
                        : secondAccount;

        // 5. Validate sufficient balance

        if (source.getBalance().compareTo(amount) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Insufficient account balance"
            );
        }

        // 6. Debit source account

        source.setBalance(
                source.getBalance().subtract(amount)
        );

        // 7. Credit destination account

        destination.setBalance(
                destination.getBalance().add(amount)
        );

        // 8. Save transfer details

        Transfer transfer = new Transfer();

        transfer.setTransactionReference(
                UUID.randomUUID().toString()
        );

        transfer.setFromAccount(source);
        transfer.setToAccount(destination);
        transfer.setAmount(amount);
        transfer.setStatus(TransferStatus.SUCCESS);

        Transfer saved =
                transferRepository.save(transfer);

        // 9. Return response

        return new TransferResponse(
                saved.getTransactionReference(),
                saved.getStatus().name(),
                saved.getAmount(),
                fromId,
                toId,
                saved.getCreatedAt()
        );
    }

    private Account findAccountForUpdate(Long accountId) {

        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Account not found: " + accountId
                        )
                );
    }
}