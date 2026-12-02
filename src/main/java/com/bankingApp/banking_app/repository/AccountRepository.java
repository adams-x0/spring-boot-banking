package com.bankingApp.banking_app.repository;


import com.bankingApp.banking_app.repository.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository
        extends JpaRepository<AccountEntity, Long> {

    //    get Account given account ID
    Optional<AccountEntity> findByAccountId(Long accountId);
}