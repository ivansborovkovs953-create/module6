package com.example.demo.service;

import com.example.demo.dto.TransactionResponse;
import com.example.demo.dto.TransferRequest;
import com.example.demo.exception.InvalidTransferException;
import com.example.demo.model.Account;
import com.example.demo.model.Transaction;
import com.example.demo.model.TransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor

public class TransferService {
    private final AccountService accountService;
    private final List<Transaction> transactions = new ArrayList<>();
    private long count = 1;


    public TransactionResponse transfer(TransferRequest transferRequest) {

        if (transferRequest.getFromAccountId().equals(transferRequest.getToAccountId())) {
            throw new InvalidTransferException("Source and destination accounts must be different");
        }

        Account fromAccount = accountService.getAccountEntity(transferRequest.getFromAccountId());
        Account toAccount = accountService.getAccountEntity(transferRequest.getToAccountId());

        if (fromAccount.getBalance().compareTo(transferRequest.getAmount()) < 0) {
            throw new InvalidTransferException("Insufficient balance: transfer amount cannot exceed available balance");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(transferRequest.getAmount()));

        toAccount.setBalance(toAccount.getBalance().add(transferRequest.getAmount()));

        LocalDateTime now = LocalDateTime.now();

        Transaction outTransaction = new Transaction(
                count++,
                fromAccount,
                TransactionType.TRANSFER_OUT,
                transferRequest.getAmount(),
                now,
                transferRequest.getNote()
        );

        Transaction inTransaction = new Transaction(
                count++,
                toAccount,
                TransactionType.TRANSFER_IN,
                transferRequest.getAmount(),
                now,
                transferRequest.getNote()
        );

        transactions.add(outTransaction);
        transactions.add(inTransaction);

        return new TransactionResponse(
                outTransaction.getId(),
                fromAccount.getId(),
                outTransaction.getType(),
                outTransaction.getAmount(),
                outTransaction.getCreatedAt(),
                outTransaction.getNote()
        );
    }

    public List<TransactionResponse> getTransactionsByAccountId(Long accountId) {
        accountService.getAccountEntity(accountId);

        return transactions.stream()
                .filter(t -> t.getAccount().getId().equals(accountId))
                .map(t -> new TransactionResponse(
                        t.getId(),
                        t.getAccount().getId(),
                        t.getType(),
                        t.getAmount(),
                        t.getCreatedAt(),
                        t.getNote()
                ))
                .toList();
    }
}
