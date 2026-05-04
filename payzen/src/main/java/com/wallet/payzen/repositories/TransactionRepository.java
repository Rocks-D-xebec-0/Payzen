package com.wallet.payzen.repositories;

import com.wallet.payzen.entity.Transaction;
import com.wallet.payzen.enums.TransactionStatus;
import com.wallet.payzen.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findByWalletId(UUID walletId);
    List<Transaction> findByWalletIdAndStatus(UUID walletId, TransactionStatus status);
    List<Transaction> findByWalletIdAndType(UUID walletId, TransactionType type);
}
