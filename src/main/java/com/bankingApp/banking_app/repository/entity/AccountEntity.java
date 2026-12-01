package com.bankingApp.banking_app.repository.entity;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@ToString
@Table(name = "accounts")
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "account_type", nullable = false, length = 10)
    private String accountType = "INDIVIDUAL";

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false, length = 10)
    private String status = "PENDING";

    // User who applied for the account
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applied_by", nullable = false)
    private BankUserEntity appliedBy;

    @Column(name = "applied_at", nullable = false)
    private OffsetDateTime appliedAt;

    // Employee who reviewed the application
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private BankUserEntity reviewedBy;

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    // User who cancelled the application
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by")
    private BankUserEntity cancelledBy;

    @Column(name = "cancelled_at")
    private OffsetDateTime cancelledAt;

    // Users associated with this account
    @ToString.Exclude
    @ManyToMany(mappedBy = "accounts")
    private Set<BankUserEntity> owners = new HashSet<>();

}

