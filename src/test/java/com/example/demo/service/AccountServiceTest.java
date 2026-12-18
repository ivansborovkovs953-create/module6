package com.example.demo.service;

import com.example.demo.dto.AccountResponse;
import com.example.demo.dto.CreateAccountRequest;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
    }

    @Test
    void createAccount_withBalance_returnsAccountResponse() {
        CreateAccountRequest request = new CreateAccountRequest("Ivan", new BigDecimal("500.00"));

        AccountResponse response = accountService.createAccount(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("LV00BANK1", response.getIban());
        assertEquals("Ivan", response.getOwnerName());
        assertEquals(new BigDecimal("500.00"), response.getBalance());
    }

    @Test
    void createAccount_withNullBalance_defaultsToZero() {
        CreateAccountRequest request = new CreateAccountRequest("Anna", null);

        AccountResponse response = accountService.createAccount(request);

        assertEquals(BigDecimal.ZERO, response.getBalance());
    }

    @Test
    void getAccountEntity_existingId_returnsAccount() {
        CreateAccountRequest request = new CreateAccountRequest("Ivan", new BigDecimal("100.00"));
        AccountResponse created = accountService.createAccount(request);

        Account entity = accountService.getAccountEntity(created.getId());

        assertEquals(created.getId(), entity.getId());
        assertEquals("Ivan", entity.getOwnerName());
    }

    @Test
    void getAccountEntity_nonExistingId_throwsException() {
        AccountNotFoundException ex = assertThrows(
                AccountNotFoundException.class,
                () -> accountService.getAccountEntity(999L)
        );
        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void getAccountById_existingId_returnsResponse() {
        AccountResponse created = accountService.createAccount(new CreateAccountRequest("Ivan", new BigDecimal("250")));

        AccountResponse found = accountService.getAccountById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals(new BigDecimal("250"), found.getBalance());
    }

    @Test
    void getAccountById_nonExistingId_throwsException() {
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccountById(42L));
    }
}
