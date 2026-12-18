package com.example.demo.controller;

import com.example.demo.dto.TransactionResponse;
import com.example.demo.exception.InvalidTransferException;
import com.example.demo.model.TransactionType;
import com.example.demo.service.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferService transferService;

    @Test
    void transfer_validRequest_returns201() throws Exception {
        TransactionResponse response = new TransactionResponse(
                1L, 1L, TransactionType.TRANSFER_OUT, new BigDecimal("150"), LocalDateTime.now(), "Dinner"
        );
        when(transferService.transfer(any())).thenReturn(response);

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fromAccountId": 1,
                                  "toAccountId": 2,
                                  "amount": 150,
                                  "note": "Dinner"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value(1))
                .andExpect(jsonPath("$.type").value("TRANSFER_OUT"))
                .andExpect(jsonPath("$.amount").value(150));
    }

    @Test
    void transfer_invalidRequest_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fromAccountId": null,
                                  "toAccountId": 2,
                                  "amount": -5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fromAccountId").exists())
                .andExpect(jsonPath("$.amount").exists());
    }

    @Test
    void transfer_insufficientBalance_returns400() throws Exception {
        when(transferService.transfer(any()))
                .thenThrow(new InvalidTransferException("Insufficient balance: transfer amount cannot exceed available balance"));

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fromAccountId": 1,
                                  "toAccountId": 2,
                                  "amount": 9999
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Insufficient balance: transfer amount cannot exceed available balance"));
    }
}