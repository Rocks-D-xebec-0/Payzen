package com.wallet.payzen.mapper;

import com.wallet.payzen.dto.request.CreateTransactionRequest;
import com.wallet.payzen.dto.response.TransactionResponse;
import com.wallet.payzen.entity.Transaction;
import com.wallet.payzen.enums.TransactionStatus;
import com.wallet.payzen.entity.Wallet;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TransactionMapper {

    public Transaction toEntity(CreateTransactionRequest request, Wallet wallet) {
        Transaction transaction = new Transaction();
        transaction.setType(request.type());
        transaction.setDescription(request.description());
        transaction.setAmount(request.amount());
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setWallet(wallet);
        return transaction;
    }

    public TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getCreatedAt()
        );
    }
}
