package com.wallet.payzen.mapper;

import com.wallet.payzen.dto.request.CreateWalletRequest;
import com.wallet.payzen.dto.response.WalletResponse;
import com.wallet.payzen.entity.User;
import com.wallet.payzen.entity.Wallet;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class WalletMapper {

    public Wallet toEntity(CreateWalletRequest request, User user) {
        Wallet wallet = new Wallet();
        wallet.setCurrency(request.currency());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCreatedAt(LocalDateTime.now());
        wallet.setUser(user);
        return wallet;
    }

    public WalletResponse toResponse(Wallet wallet) {
        return new WalletResponse(wallet.getId(), wallet.getCurrency(), wallet.getBalance(), wallet.getCreatedAt());
    }
}
