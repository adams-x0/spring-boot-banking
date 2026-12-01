package com.bankingApp.banking_app.repository;

import com.bankingApp.banking_app.controller.dto.CustomerAccountDTO;
import com.bankingApp.banking_app.repository.entity.BankUserEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

// Spring Data supplies the implementation at runtime.
// BankUserEntity is the managed entity; Long is its primary key type.
public interface UserRepository
    extends JpaRepository<BankUserEntity, Long> {

//    Used to retrieve a user by username, including during login.
    Optional<BankUserEntity> findByUsername (String username);

//    Used to check whether a registration username is already taken.
    boolean existsByUsername(String username);

//    get all users by role
    List<BankUserEntity> findByRole(String role);


    @Query("""
        SELECT new com.bankingApp.banking_app.controller.dto.CustomerAccountDTO(
            u.userId,
            u.username,
            u.firstName,
            u.role,
            a.accountId,
            a.accountType,
            a.balance,
            a.status
        )
        FROM BankUserEntity u
        LEFT JOIN AccountEntity a
            ON a.appliedBy = u
        WHERE u.role = 'CUSTOMER'
    """)
    List<CustomerAccountDTO> findAllCustomersWithAccountsDetails();


    Optional<BankUserEntity> getUserByUserId(long userId);

}

//"Repository is an interface because Spring Data JPA generates the implementation at runtime. We define the methods we need, such as findByUsername, and Spring creates the concrete class automatically, reducing boilerplate code and allowing us to program against an abstraction rather than a specific implementation."