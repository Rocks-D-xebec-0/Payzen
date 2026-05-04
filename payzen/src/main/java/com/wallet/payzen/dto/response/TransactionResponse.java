package com.wallet.payzen.dto.response;

import com.wallet.payzen.enums.TransactionStatus;
import com.wallet.payzen.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        TransactionType type,
        String description,
        BigDecimal amount,
        TransactionStatus status,
        LocalDateTime createdAt
) {}
