package com.bankingApp.banking_app.repository;


import com.bankingApp.banking_app.repository.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {

//    get Account given account ID
    Optional<Account> findByAccountId(Long accountId);
}
