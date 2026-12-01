package com.bankingApp.banking_app.repository;

import com.bankingApp.banking_app.repository.entity.AccountOwnerEntity;
import com.bankingApp.banking_app.repository.entity.AccountOwnerId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountOwnerRepository
        extends JpaRepository<AccountOwnerEntity, AccountOwnerId> {
}
// Repository providing CRUD operations for account-owner relationships using a composite key.