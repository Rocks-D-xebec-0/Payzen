package com.wallet.payzen.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateWalletRequest(
        @NotBlank String currency,
        @NotNull UUID userId
) {}
