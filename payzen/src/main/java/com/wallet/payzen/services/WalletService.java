package com.wallet.payzen.services;

import com.wallet.payzen.dto.request.CreateWalletRequest;
import com.wallet.payzen.dto.response.WalletResponse;
import com.wallet.payzen.entity.User;
import com.wallet.payzen.erros.ResourceNotFoundException;
import com.wallet.payzen.erros.WalletAlreadyExistsException;
import com.wallet.payzen.mapper.WalletMapper;
import com.wallet.payzen.repositories.UserRepository;
import com.wallet.payzen.repositories.WalletRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final WalletMapper walletMapper;

    public WalletService(WalletRepository walletRepository, UserRepository userRepository, WalletMapper walletMapper) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.walletMapper = walletMapper;
    }

    public WalletResponse createWallet(CreateWalletRequest request) {
        if (walletRepository.findByUserId(request.userId()).isPresent()) {
            throw new WalletAlreadyExistsException(request.userId());
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));

        return walletMapper.toResponse(walletRepository.save(walletMapper.toEntity(request, user)));
    }

    public WalletResponse getWalletById(UUID id) {
        return walletRepository.findById(id)
                .map(walletMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found: " + id));
    }

    public WalletResponse getWalletByUserId(UUID userId) {
        return walletRepository.findByUserId(userId)
                .map(walletMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user: " + userId));
    }
}
