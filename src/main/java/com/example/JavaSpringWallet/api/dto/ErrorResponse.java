package com.example.JavaSpringWallet.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record ErrorResponse(
        @Schema(description = "Машиночитаемый код ошибки", example = "WALLET_NOT_FOUND")
        String code,
        @Schema(description = "Человекочитаемое сообщение", example = "Wallet not found: 11111111-1111-1111-1111-111111111111")
        String message,
        @Schema(description = "Время ошибки в UTC", example = "2026-04-21T10:15:30Z")
        Instant timestamp,
        @Schema(description = "Путь запроса", example = "/api/v1/wallets/11111111-1111-1111-1111-111111111111")
        String path
) {
}
