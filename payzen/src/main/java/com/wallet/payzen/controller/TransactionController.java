package com.wallet.payzen.controller;

import com.wallet.payzen.dto.request.CreateTransactionRequest;
import com.wallet.payzen.dto.response.TransactionResponse;
import com.wallet.payzen.enums.TransactionStatus;
import com.wallet.payzen.enums.TransactionType;
import com.wallet.payzen.services.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createTransaction(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable UUID id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }

    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByWalletId(@PathVariable UUID walletId) {
        return ResponseEntity.ok(transactionService.getTransactionsByWalletId(walletId));
    }

    @GetMapping("/wallet/{walletId}/status/{status}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByStatus(
            @PathVariable UUID walletId,
            @PathVariable TransactionStatus status) {
        return ResponseEntity.ok(transactionService.getTransactionsByWalletIdAndStatus(walletId, status));
    }

    @GetMapping("/wallet/{walletId}/type/{type}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByType(
            @PathVariable UUID walletId,
            @PathVariable TransactionType type) {
        return ResponseEntity.ok(transactionService.getTransactionsByWalletIdAndType(walletId, type));
    }
}
