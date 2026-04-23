package com.example.JavaSpringWallet.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletResponse(
        @Schema(description = "Идентификатор кошелька", example = "11111111-1111-1111-1111-111111111111")
        UUID walletId,
        @Schema(description = "Текущий баланс", example = "950.00")
        BigDecimal balance
) {
}
