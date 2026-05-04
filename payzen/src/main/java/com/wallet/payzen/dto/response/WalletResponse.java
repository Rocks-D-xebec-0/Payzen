package com.wallet.payzen.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record WalletResponse(
        UUID id,
        String currency,
        BigDecimal balance,
        LocalDateTime createdAt
) {}
