package com.example.JavaSpringWallet.api;

import com.example.JavaSpringWallet.api.dto.WalletOperationRequest;
import com.example.JavaSpringWallet.api.dto.WalletResponse;
import com.example.JavaSpringWallet.domain.Wallet;
import com.example.JavaSpringWallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Wallet", description = "Операции с кошельком и балансом")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/wallet")
    @Operation(summary = "Изменить баланс кошелька", description = "Выполняет DEPOSIT или WITHDRAW для указанного кошелька.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Операция выполнена",
                    content = @Content(schema = @Schema(implementation = WalletResponse.class))),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос"),
            @ApiResponse(responseCode = "404", description = "Кошелек не найден"),
            @ApiResponse(responseCode = "409", description = "Недостаточно средств")
    })
    public WalletResponse applyOperation(@Valid @RequestBody WalletOperationRequest request) {
        Wallet wallet = walletService.applyOperation(request);
        return new WalletResponse(wallet.getId(), wallet.getBalance());
    }

    @GetMapping("/wallets/{walletId}")
    @Operation(summary = "Получить баланс кошелька")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Баланс получен",
                    content = @Content(schema = @Schema(implementation = WalletResponse.class))),
            @ApiResponse(responseCode = "404", description = "Кошелек не найден"),
            @ApiResponse(responseCode = "400", description = "Некорректный walletId")
    })
    public WalletResponse getWalletBalance(@PathVariable UUID walletId) {
        Wallet wallet = walletService.getWallet(walletId);
        return new WalletResponse(wallet.getId(), wallet.getBalance());
    }

    @GetMapping("/wallets")
    @Operation(summary = "Получить кошельки")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Балансы получены",
                    content = @Content(schema = @Schema(implementation = WalletResponse[].class))),
            @ApiResponse(responseCode = "404", description = "Кошельков не найдено")
    })
    public List<WalletResponse> getAllWallets() {
        return walletService
                .getAllWallets().stream()
                .map(wallet -> new WalletResponse(wallet.getId(), wallet.getBalance()))
                .toList();
    }
}
