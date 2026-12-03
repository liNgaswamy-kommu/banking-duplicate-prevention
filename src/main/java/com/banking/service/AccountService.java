package com.banking.service;

import com.banking.dto.AccountRequest;
import com.banking.dto.AccountResponse;

import com.banking.entity.Account;
import com.banking.entity.Customer;

import com.banking.repository.AccountRepository;
import com.banking.repository.CustomerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {

        Customer customer = customerRepository.findById(request.customerId())
                                                .orElseThrow(() ->new IllegalArgumentException
                                                        ("Customer not found")
                                                );

        Account account = new Account();

        account.setCustomer(customer);

        account.setAccountNumber(generateAccountNumber());

        account.setBalance(request.openingBalance());

        account.setCurrency("INR");

        Account saved = accountRepository.save(account);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId) {

        Account account =
                accountRepository.findById(accountId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Account not found"
                                )
                        );

        return mapToResponse(account);
    }

    private String generateAccountNumber() {

        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16);
    }

    private AccountResponse mapToResponse(Account account) {

        return new AccountResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getCustomer().getCustomerId(),
                account.getBalance(),
                account.getCurrency()
        );
    }
}