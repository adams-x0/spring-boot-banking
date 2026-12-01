package com.bankingApp.banking_app.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor //JPA needs a no-argument constructor to load entities.
@Entity
@ToString
@Table(name = "bank_users")
public class BankUserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 10)
    private String role = "CUSTOMER";

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    // Accounts owned by this user
    @ToString.Exclude
    @ManyToMany
    @JoinTable(
            name = "account_owners",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "account_id")
    )
    private Set<AccountEntity> accounts = new HashSet<>();



    //    Constructor used when registering a new customer.
    public BankUserEntity(
            String username,
            String passwordHash,
            String firstName,
            String lastName,
            String email
    ) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.lastName = lastName;
        this.firstName = firstName;
    }

    public BankUserEntity(
            String firstName,
            Long userId,
            OffsetDateTime createdAt,
            String email, String role,
            String lastName,
            String passwordHash,
            String username
    ) {
        this.firstName = firstName;
        this.userId = userId;
        this.createdAt = createdAt;
        this.email = email;
        this.role = role;
        this.lastName = lastName;
        this.passwordHash = passwordHash;
        this.username = username;
    }

    //    Supply the timestamp before JPA inserts a new user.
    @PrePersist // Run this method automatically right before the entity is inserted into the database.
    private void initializeCreatedAt() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }

}