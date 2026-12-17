package com.example.demo.service;

import com.example.demo.dto.AccountResponse;
import com.example.demo.dto.CreateAccountRequest;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.model.Account;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class AccountService {
    private final Map<Long, Account> accounts = new HashMap<>();
    private long count = 1;

    public AccountResponse createAccount(CreateAccountRequest request) {
        Account account = new Account();
        account.setId(count);
        account.setIban("LV00BANK" + count);
        count++;

        if (request.getBalance() != null) {
            account.setBalance(request.getBalance());
        } else {
            account.setBalance(BigDecimal.ZERO);
        }

        account.setOwnerName(request.getOwnerName());

        accounts.put(account.getId(), account);

        return new AccountResponse(account.getId(), account.getIban(), request.getOwnerName(), account.getBalance());
    }

    public Account getAccountEntity(Long id) {
        Account account = accounts.get(id);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + id);
        }
        return account;
    }

    public AccountResponse getAccountById(Long id) {
        Account account = getAccountEntity(id);

        return new AccountResponse(account.getId(), account.getIban(), account.getOwnerName(), account.getBalance());
    }
}
