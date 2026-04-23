package com.example.JavaSpringWallet.api;

import com.example.JavaSpringWallet.api.dto.WalletOperationRequest;
import com.example.JavaSpringWallet.domain.OperationType;
import com.example.JavaSpringWallet.domain.Wallet;
import com.example.JavaSpringWallet.exception.InsufficientFundsException;
import com.example.JavaSpringWallet.exception.WalletNotFoundException;
import com.example.JavaSpringWallet.service.WalletService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = WalletController.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WalletService walletService;

    @Test
    void shouldDepositSuccessfully() throws Exception {
        UUID walletId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Wallet wallet = new Wallet(walletId, new BigDecimal("1500.00"));

        when(walletService.applyOperation(any(WalletOperationRequest.class))).thenReturn(wallet);

        WalletOperationRequest request = new WalletOperationRequest(walletId, OperationType.DEPOSIT, new BigDecimal("500.00"));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(1500.00));
    }

    @Test
    void shouldReturnBalance() throws Exception {
        UUID walletId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(walletService.getWallet(eq(walletId))).thenReturn(new Wallet(walletId, new BigDecimal("700.00")));

        mockMvc.perform(get("/api/v1/wallets/{walletId}", walletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(700.00));
    }

    @Test
    void shouldReturnNotFoundForUnknownWallet() throws Exception {
        UUID walletId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        when(walletService.getWallet(eq(walletId))).thenThrow(new WalletNotFoundException(walletId));

        mockMvc.perform(get("/api/v1/wallets/{walletId}", walletId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("WALLET_NOT_FOUND"));
    }

    @Test
    void shouldReturnConflictForInsufficientFunds() throws Exception {
        UUID walletId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(walletService.applyOperation(any(WalletOperationRequest.class)))
                .thenThrow(new InsufficientFundsException(walletId));

        String json = """
                {
                  "walletId": "11111111-1111-1111-1111-111111111111",
                  "operationType": "WITHDRAW",
                  "amount": 1000000.00
                }
                """;

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_FUNDS"));
    }

    @Test
    void shouldReturnBadRequestForInvalidJson() throws Exception {
        String invalidJson = """
                {
                  "walletId": "not-uuid",
                  "operationType": "WITHDRAW",
                  "amount": 1.00
                }
                """;

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}
