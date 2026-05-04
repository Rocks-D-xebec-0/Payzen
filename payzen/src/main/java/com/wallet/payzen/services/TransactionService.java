package com.wallet.payzen.services;

import com.wallet.payzen.dto.request.CreateTransactionRequest;
import com.wallet.payzen.dto.response.TransactionResponse;
import com.wallet.payzen.entity.Transaction;
import com.wallet.payzen.enums.TransactionStatus;
import com.wallet.payzen.enums.TransactionType;
import com.wallet.payzen.entity.Wallet;
import com.wallet.payzen.erros.InsufficientFundsException;
import com.wallet.payzen.erros.ResourceNotFoundException;
import com.wallet.payzen.mapper.TransactionMapper;
import com.wallet.payzen.repositories.TransactionRepository;
import com.wallet.payzen.repositories.WalletRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final TransactionMapper transactionMapper;

    public TransactionService(TransactionRepository transactionRepository, WalletRepository walletRepository, TransactionMapper transactionMapper) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.transactionMapper = transactionMapper;
    }

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        Wallet wallet = walletRepository.findById(request.walletId())
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found: " + request.walletId()));

        updateBalance(wallet, request);
        walletRepository.save(wallet);

        Transaction transaction = transactionMapper.toEntity(request, wallet);
        transaction.setStatus(TransactionStatus.COMPLETED);

        return transactionMapper.toResponse(transactionRepository.save(transaction));
    }

    public TransactionResponse getTransactionById(UUID id) {
        return transactionRepository.findById(id)
                .map(transactionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
    }

    public List<TransactionResponse> getTransactionsByWalletId(UUID walletId) {
        return transactionRepository.findByWalletId(walletId).stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    public List<TransactionResponse> getTransactionsByWalletIdAndStatus(UUID walletId, TransactionStatus status) {
        return transactionRepository.findByWalletIdAndStatus(walletId, status).stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    public List<TransactionResponse> getTransactionsByWalletIdAndType(UUID walletId, TransactionType type) {
        return transactionRepository.findByWalletIdAndType(walletId, type).stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    private void updateBalance(Wallet wallet, CreateTransactionRequest request) {
        switch (request.type()) {
            case DEPOSIT -> wallet.setBalance(wallet.getBalance().add(request.amount()));
            case WITHDRAWAL, TRANSFER -> {
                if (wallet.getBalance().compareTo(request.amount()) < 0) {
                    throw new InsufficientFundsException();
                }
                wallet.setBalance(wallet.getBalance().subtract(request.amount()));
            }
        }
    }
}
