package com.bankingApp.banking_app.repository;

import com.bankingApp.banking_app.repository.entity.BankUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Spring Data supplies the implementation at runtime.
// BankUserEntity is the managed entity; Long is its primary key type.
public interface BankUserRepository
    extends JpaRepository<BankUserEntity, Long> {

//    Used to retrieve a user by username, including during login.
    Optional<BankUserEntity> findByUsername (String username);

//    Used to check whether a registration username is already taken.
    boolean existsByUsername(String username);
}

//"Repository is an interface because Spring Data JPA generates the implementation at runtime. We define the methods we need, such as findByUsername, and Spring creates the concrete class automatically, reducing boilerplate code and allowing us to program against an abstraction rather than a specific implementation."