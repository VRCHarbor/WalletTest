package com.example.JavaSpringWallet.service;

import com.example.JavaSpringWallet.api.dto.WalletOperationRequest;
import com.example.JavaSpringWallet.domain.OperationType;
import com.example.JavaSpringWallet.domain.Wallet;
import com.example.JavaSpringWallet.exception.InsufficientFundsException;
import com.example.JavaSpringWallet.exception.WalletNotFoundException;
import com.example.JavaSpringWallet.repo.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public Wallet applyOperation(WalletOperationRequest request) {
        UUID walletId = request.walletId();

        if (request.operationType() == OperationType.DEPOSIT) {
            return walletRepository.deposit(walletId, request.amount())
                    .orElseThrow(() -> new WalletNotFoundException(walletId));
        }

        return walletRepository.withdraw(walletId, request.amount())
                .orElseGet(() -> {
                    if (!walletRepository.existsById(walletId)) {
                        throw new WalletNotFoundException(walletId);
                    }
                    throw new InsufficientFundsException(walletId);
                });
    }

    @Transactional(readOnly = true)
    public Wallet getWallet(UUID walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
    }

    public List<Wallet> getAllWallets() {
        return walletRepository.getAll();
    }
}
