package com.wallet.payzen.erros;

import java.util.UUID;

public class WalletAlreadyExistsException extends RuntimeException {
    public WalletAlreadyExistsException(UUID userId) {
        super("User already has a wallet: " + userId);
    }
}
