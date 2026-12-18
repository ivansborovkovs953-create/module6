package com.example.demo.controller;

import com.example.demo.dto.AccountResponse;
import com.example.demo.dto.TransactionResponse;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.model.TransactionType;
import com.example.demo.service.AccountService;
import com.example.demo.service.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private TransferService transferService;

    @Test
    void createAccount_validRequest_returns201() throws Exception {
        AccountResponse response = new AccountResponse(1L, "LV00BANK1", "Ivan", new BigDecimal("500"));
        when(accountService.createAccount(any())).thenReturn(response);

        mockMvc.perform(post("/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ownerName": "Ivan",
                                  "balance": 500
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.iban").value("LV00BANK1"))
                .andExpect(jsonPath("$.ownerName").value("Ivan"))
                .andExpect(jsonPath("$.balance").value(500));
    }

    @Test
    void createAccount_invalidRequest_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ownerName": "",
                                  "balance": -10
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ownerName").exists())
                .andExpect(jsonPath("$.balance").exists());
    }

    @Test
    void getAccount_existingId_returns200() throws Exception {
        AccountResponse response = new AccountResponse(1L, "LV00BANK1", "Ivan", new BigDecimal("500"));
        when(accountService.getAccountById(1L)).thenReturn(response);

        mockMvc.perform(get("/account/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ownerName").value("Ivan"));
    }

    @Test
    void getAccount_nonExistingId_returns404() throws Exception {
        when(accountService.getAccountById(999L))
                .thenThrow(new AccountNotFoundException("Account not found: 999"));

        mockMvc.perform(get("/account/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Account not found: 999"));
    }

    @Test
    void getTransactions_existingId_returns200() throws Exception {
        TransactionResponse tx = new TransactionResponse(
                1L, 1L, TransactionType.TRANSFER_OUT, new BigDecimal("100"), LocalDateTime.now(), "Rent"
        );
        when(transferService.getTransactionsByAccountId(1L)).thenReturn(List.of(tx));

        mockMvc.perform(get("/account/1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].type").value("TRANSFER_OUT"))
                .andExpect(jsonPath("$[0].amount").value(100));
    }
}