package com.bankingApp.banking_app.service;

import com.bankingApp.banking_app.controller.dto.AccountResponse;
import com.bankingApp.banking_app.exception.BadRequestException;
import com.bankingApp.banking_app.exception.ResourceNotFoundException;
import com.bankingApp.banking_app.exception.UnauthorizedException;
import com.bankingApp.banking_app.repository.AccountRepository;

import com.bankingApp.banking_app.repository.UserRepository;
import com.bankingApp.banking_app.repository.entity.Account;
import com.bankingApp.banking_app.repository.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

@Service
public class AccountService {


    private UserRepository userRepository;
    private AccountRepository accountRepository;

    @Autowired
    public AccountService(UserRepository userRepository, AccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }


    public Account getAccountByAccountId(long accountId) {
        return accountRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }






    /**TASK 2 - JT
     * 2.1 Approving/denying accounts
     * */
    @Transactional
    public Account approveAccount(long accountId, long adminId) {

        // Find admin
        User admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Admin not found"));

        // Verify admin permissions
        if (!admin.getRole().equals("ADMIN")) {
            throw new UnauthorizedException(
                    "You are not authorized to approve accounts");
        }

        // Find account
        Account account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        // Verify account status
        if (!account.getStatus().equals("PENDING")) {
            throw new BadRequestException(
                    "Only pending accounts can be approved");
        }

        // Approve account
        account.setStatus("APPROVED");
        account.setReviewedBy(admin);
        account.setReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return accountRepository.save(account);
    }

    /**TASK 2 - JT
     * 2.1 Approving/denying accounts
     * */
    @Transactional
    public Account denyAccount(long accountId, long adminId) {

        // Find admin
        User admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Admin not found"));

        // Verify admin permissions
        if (!admin.getRole().equals("ADMIN")) {
            throw new UnauthorizedException(
                    "You are not authorized to approve accounts");
        }

        // Find account
        Account account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        // Verify account status
        if (!account.getStatus().equals("APPROVED")) {
            throw new BadRequestException(
                    "Only APPROVED accounts can be DENIED");
        }

        // Approve account
        account.setStatus("DENIED");
        account.setReviewedBy(admin);
        account.setReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return accountRepository.save(account);
    }


//    more methods or actions below
}
