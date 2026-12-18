package com.example.demo.service;

import com.example.demo.dto.TransactionResponse;
import com.example.demo.dto.TransferRequest;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.exception.InvalidTransferException;
import com.example.demo.model.Account;
import com.example.demo.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private TransferService transferService;

    @Test
    void transfer_validRequest_updatesBalancesAndRecordsTransactions() {
        Account from = new Account(1L, "LV00BANK1", "Ivan", new BigDecimal("500.00"));
        Account to = new Account(2L, "LV00BANK2", "Anna", new BigDecimal("100.00"));
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("150.00"), "Dinner");

        when(accountService.getAccountEntity(1L)).thenReturn(from);
        when(accountService.getAccountEntity(2L)).thenReturn(to);

        TransactionResponse response = transferService.transfer(request);

        assertEquals(new BigDecimal("350.00"), from.getBalance());
        assertEquals(new BigDecimal("250.00"), to.getBalance());
        assertEquals(1L, response.getAccountId());
        assertEquals(TransactionType.TRANSFER_OUT, response.getType());
        assertEquals(new BigDecimal("150.00"), response.getAmount());
        assertEquals("Dinner", response.getNote());

        List<TransactionResponse> fromHistory = transferService.getTransactionsByAccountId(1L);
        List<TransactionResponse> toHistory = transferService.getTransactionsByAccountId(2L);
        assertEquals(1, fromHistory.size());
        assertEquals(TransactionType.TRANSFER_OUT, fromHistory.get(0).getType());
        assertEquals(1, toHistory.size());
        assertEquals(TransactionType.TRANSFER_IN, toHistory.get(0).getType());
    }

    @Test
    void transfer_sameAccount_throwsInvalidTransferException() {
        TransferRequest request = new TransferRequest(1L, 1L, new BigDecimal("50.00"), "Self");

        InvalidTransferException ex = assertThrows(
                InvalidTransferException.class,
                () -> transferService.transfer(request)
        );
        assertEquals("Source and destination accounts must be different", ex.getMessage());
    }

    @Test
    void transfer_insufficientBalance_throwsInvalidTransferException() {
        Account from = new Account(1L, "LV00BANK1", "Ivan", new BigDecimal("50.00"));
        Account to = new Account(2L, "LV00BANK2", "Anna", new BigDecimal("100.00"));
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("200.00"), "Too much");

        when(accountService.getAccountEntity(1L)).thenReturn(from);
        when(accountService.getAccountEntity(2L)).thenReturn(to);

        InvalidTransferException ex = assertThrows(
                InvalidTransferException.class,
                () -> transferService.transfer(request)
        );
        assertEquals("Insufficient balance: transfer amount cannot exceed available balance", ex.getMessage());
    }

    @Test
    void getTransactionsByAccountId_nonExistingAccount_throwsException() {
        when(accountService.getAccountEntity(999L))
                .thenThrow(new AccountNotFoundException("Account not found: 999"));

        assertThrows(
                AccountNotFoundException.class,
                () -> transferService.getTransactionsByAccountId(999L)
        );
    }
}