package com.bankingApp.banking_app.repository;

import com.bankingApp.banking_app.repository.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {
}