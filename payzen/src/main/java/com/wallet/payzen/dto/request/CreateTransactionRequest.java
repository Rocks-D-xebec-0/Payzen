package com.wallet.payzen.dto.request;

import com.wallet.payzen.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateTransactionRequest(
        @NotNull TransactionType type,
        String description,
        @NotNull @Positive BigDecimal amount,
        @NotNull UUID walletId
) {}
