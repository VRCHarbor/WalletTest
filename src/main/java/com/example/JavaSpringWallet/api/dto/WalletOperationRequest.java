package com.example.JavaSpringWallet.api.dto;

import com.example.JavaSpringWallet.domain.OperationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletOperationRequest(
        @NotNull
        @Schema(description = "Идентификатор кошелька", example = "11111111-1111-1111-1111-111111111111")
        UUID walletId,
        @NotNull
        @Schema(description = "Тип операции", example = "DEPOSIT")
        OperationType operationType,
        @NotNull
        @DecimalMin(value = "0.01")
        @Schema(description = "Сумма операции", example = "100.00")
        BigDecimal amount
) {
}
