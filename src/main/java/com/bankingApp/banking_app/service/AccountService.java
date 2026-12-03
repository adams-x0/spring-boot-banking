package com.bankingApp.banking_app.service;

import com.bankingApp.banking_app.exception.BadRequestException;
import com.bankingApp.banking_app.exception.ResourceNotFoundException;
import com.bankingApp.banking_app.exception.UnauthorizedException;
import com.bankingApp.banking_app.repository.AccountRepository;
import com.bankingApp.banking_app.repository.TransactionRepository;
import com.bankingApp.banking_app.repository.UserRepository;
import com.bankingApp.banking_app.repository.entity.AccountEntity;
import com.bankingApp.banking_app.repository.entity.AccountOwnerEntity;
import com.bankingApp.banking_app.repository.entity.BankTransactionEntity;
import com.bankingApp.banking_app.repository.entity.BankUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;

@Service
public class AccountService {


    private UserRepository userRepository;
    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;

    @Autowired
    public AccountService(UserRepository userRepository, AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }


    public AccountEntity getAccountByAccountId(long accountId) {
        return accountRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }



    /**
     * Withdraw money as admin from customers account
     *
     * */
    @Transactional
    public AccountEntity withdraw(long accountId, long performedBy, BigDecimal amount) {

        // Find account
        AccountEntity account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        // Find employee/admin
        BankUserEntity empOrAdmin = userRepository.findById(performedBy)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Verify permissions
        if (!"ADMIN".equals(empOrAdmin.getRole())) {

            throw new UnauthorizedException(
                    "You are not authorized to WITHDRAW. Admin only.");
        }

        // Validate withdrawal amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Withdrawal amount must be greater than zero");
        }

        // Check account status
        if (!"APPROVED".equals(account.getStatus())) {
            throw new BadRequestException(
                    "Account status does not allow WITHDRAW");
        }

        // Check sufficient funds
        if (account.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }

        // Deduct balance
        account.setBalance(account.getBalance().subtract(amount));

        // Save transaction, it works but not a requirement... thus omit it.
//        saveTransaction("WITHDRAWAL", amount, account.getAccountId(), performedBy);

        // Save and return updated account
        return accountRepository.save(account);
    }


    @Transactional
    public AccountEntity deposit(long accountId, long performedBy, BigDecimal amount) {

        // Find account
        AccountEntity account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));


        // Find employee/admin
        BankUserEntity empOrAdmin = userRepository.findById(performedBy)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));


        // Verify permissions
        if (!"ADMIN".equals(empOrAdmin.getRole())) {
            throw new UnauthorizedException(
                    "You are not authorized to DEPOSIT. Admin only.");
        }

        // Validate deposit amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Deposit amount must be greater than zero");
        }

        // Check account status
        if (!"APPROVED".equals(account.getStatus())) {
            throw new BadRequestException(
                    "Account status does not allow DEPOSIT");
        }

        // Add money to account
        account.setBalance(account.getBalance().add(amount));

        // Save updated account
        return accountRepository.save(account);
    }




    /**TASK 2 - JT
     * 2.1 Approving/denying accounts
     * */
    @Transactional
    public AccountEntity approveAccount(long accountId, long reviewerId) {

        BankUserEntity reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reviewer not found."
                ));

        // Both employees and admins may review account applications.
        if (!"EMPLOYEE".equals(reviewer.getRole())
                && !"ADMIN".equals(reviewer.getRole())) {
            throw new UnauthorizedException(
                    "Only employees and admins can approve accounts."
            );
        }

        // Use the same account lock as invitation acceptance/decline.
        // The lock stays held until this transaction finishes.
        AccountEntity account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found."
                ));

        if (!"PENDING".equals(account.getStatus())) {
            throw new BadRequestException(
                    "Only pending accounts can be approved."
            );
        }

        if ("JOINT".equals(account.getAccountType())) {
            validateJointOwnerships(account);
        } else if (!"INDIVIDUAL".equals(account.getAccountType())) {
            throw new BadRequestException(
                    "Unsupported account type."
            );
        }

        // Change review information only after all checks pass.
        account.setStatus("APPROVED");
        account.setReviewedBy(reviewer);
        account.setReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return accountRepository.save(account);
    }

    /**TASK 2 - JT
     * 2.1 Approving/denying accounts
     * */
    @Transactional
    public AccountEntity denyAccount(long accountId, long reviewerId) {

        BankUserEntity reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reviewer not found."
                ));

        // Both employees and admins can deny pending applications.
        if (!"EMPLOYEE".equals(reviewer.getRole())
                && !"ADMIN".equals(reviewer.getRole())) {
            throw new UnauthorizedException(
                    "Only employees and admins can deny accounts."
            );
        }

        // Coordinate with approval and invitation responses.
        AccountEntity account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found."
                ));

        if (!"PENDING".equals(account.getStatus())) {
            throw new BadRequestException(
                    "Only pending accounts can be denied."
            );
        }

        // Denial does not require invited customers to accept first.
        // Keep ownership records unchanged for history.
        account.setStatus("DENIED");
        account.setReviewedBy(reviewer);
        account.setReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return accountRepository.save(account);
    }


    @Transactional
    public AccountEntity transfer(BigDecimal amount, long sourceAccountId, long destinationAccountId, long adminId) {

        // Find source account
        AccountEntity sourceAccount = accountRepository.findByAccountId(sourceAccountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Source account not found"));


        // Find destination account
        AccountEntity destinationAccount = accountRepository.findByAccountId(destinationAccountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Destination account not found"));


        // Find admin/employee
        BankUserEntity admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Admin not found"));

        // Verify permissions
        if (!"ADMIN".equals(admin.getRole())) {

            throw new UnauthorizedException(
                    "You are not authorized to DEPOSIT. Admin only.");
        }

        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Deposit amount must be greater than zero");
        }

        // Check source account status
        if (!"APPROVED".equals(sourceAccount.getStatus())) {
            throw new BadRequestException(
                    "Source account status does not allow DEPOSIT");
        }

        // Check destination account status
        if (!"APPROVED".equals(destinationAccount.getStatus())) {
            throw new BadRequestException(
                    "Destination account status does not allow DEPOSIT");
        }

        // Check sufficient funds
        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds");
        }

        // Deduct from source account
        sourceAccount.setBalance(
                sourceAccount.getBalance().subtract(amount));

        // Add to destination account
        destinationAccount.setBalance(
                destinationAccount.getBalance().add(amount));


        // Save updated accounts
        accountRepository.save(sourceAccount);
        return accountRepository.save(destinationAccount);
    }



    @Transactional
    public AccountEntity cancelAccount(long accountId, long adminId) {

        // Find admin
        BankUserEntity admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Admin not found"));

        // Verify admin permissions
        if (!admin.getRole().equals("ADMIN")) {
            throw new UnauthorizedException(
                    "You are not authorized to approve accounts. ADMIN only.");
        }


        // Find account
        AccountEntity account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        // Verify account status
        if (!account.getStatus().equals("APPROVED") && !account.getStatus().equals("PENDING")) {
            throw new BadRequestException(
                    "Only PENDING or APPROVED accounts can be CANCELLED");
        }

        // Verify account balance
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BadRequestException(
                    "Balance must be ZERO to CANCEL account");
        }

        // Approve account
        account.setStatus("CANCELLED");
        account.setReviewedBy(admin);
        account.setCancelledBy(admin);
        account.setReviewedAt(OffsetDateTime.now(ZoneOffset.UTC));
        account.setCancelledAt(OffsetDateTime.now(ZoneOffset.UTC));

        return accountRepository.save(account);
    }





    //    helper method, implemened successfully. not a requirement.
    private BankTransactionEntity saveTransaction(String transactionType, BigDecimal amount, long sourceAccountId, long performedBy) {


//        get account and user (employee) object from db
        AccountEntity accountSource = accountRepository.findByAccountId(sourceAccountId).orElseThrow(() -> new RuntimeException("Account not found"));
        BankUserEntity employee = userRepository.findById(performedBy).orElseThrow(() -> new RuntimeException("User not found"));

//        set values for transaction object
        BankTransactionEntity transaction = new BankTransactionEntity();
        transaction.setTransactionType(transactionType);
        transaction.setAmount(amount);
        transaction.setSourceAccount(accountSource);
        transaction.setPerformedBy(employee);

//        insert current transaction inside the transactions table.
        transactionRepository.save(transaction);

        return transaction;
    }


    private void validateJointOwnerships(AccountEntity account) {

        Set<AccountOwnerEntity> ownerships = account.getOwnerships();

        if (ownerships == null || ownerships.size() < 2) {
            throw new BadRequestException(
                    "A joint account requires at least two accepted owners."
            );
        }

        Set<Long> ownerIds = new HashSet<>();

        for (AccountOwnerEntity ownership : ownerships) {
            if (ownership == null
                    || ownership.getUser() == null
                    || ownership.getUser().getUserId() == null) {
                throw new BadRequestException(
                        "The joint account contains an invalid ownership record."
                );
            }

            if (!"ACCEPTED".equals(ownership.getOwnershipStatus())) {
                throw new BadRequestException(
                        "All joint-account owners must accept before approval."
                );
            }

            ownerIds.add(ownership.getUser().getUserId());
        }

        // Count distinct users, not just ownership objects.
        if (ownerIds.size() < 2) {
            throw new BadRequestException(
                    "A joint account requires at least two distinct owners."
            );
        }

        if (account.getAppliedBy() == null
                || !ownerIds.contains(account.getAppliedBy().getUserId())) {
            throw new BadRequestException(
                    "The applicant must be an accepted owner."
            );
        }
    }
}