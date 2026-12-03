package com.bankingApp.banking_app.service;

import com.bankingApp.banking_app.exception.BadRequestException;
import com.bankingApp.banking_app.exception.ResourceNotFoundException;
import com.bankingApp.banking_app.exception.UnauthorizedException;
import com.bankingApp.banking_app.repository.AccountRepository;
import com.bankingApp.banking_app.repository.TransactionRepository;
import com.bankingApp.banking_app.repository.UserRepository;
import com.bankingApp.banking_app.repository.entity.AccountEntity;
import com.bankingApp.banking_app.repository.entity.BankUserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @InjectMocks
    private AccountService accountService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    
    /***
     * ONE TEST
     * Testing deposit() from accoutService class.
     * */
    @Test
    @DisplayName("Deposit negative amount into account")
    public void depositNegativeAmount() {

        long accountId = 100l;
        long adminId = 1l;
        BigDecimal negativeAmount = new BigDecimal(-10);

        BankUserEntity admin = new BankUserEntity();
        admin.setRole("ADMIN");
        admin.setUserId(adminId);


        AccountEntity account = new AccountEntity();
        account.setAccountId(accountId);
        account.setBalance(new BigDecimal("500.00"));
        account.setStatus("APPROVED");

//        act and assert
        when(userRepository.findById(adminId)).thenReturn(Optional.of(admin));
        when(accountRepository.findByAccountId(accountId)).thenReturn((Optional.of(account)));

        BadRequestException exception = assertThrows(BadRequestException.class, ()->accountService.deposit(accountId, adminId, negativeAmount));

        assertEquals("Deposit amount must be greater than zero", exception.getMessage());

//        balance is unchanged becuase transaction did not go through.
        assertEquals(0, new BigDecimal("500.00").compareTo(account.getBalance()));

        /** Verify account was not saved because NEGATIVE deposit is not allowed
         * */
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }



    /**
     * THREE TESTS
     * Testing withdraw method from Account Service
     * **/
    @Test
    @DisplayName("withdraw fail due to insufficient funds")
    public void withdrawInsufficientFunds() {
        // Arrange
        long accountId = 1L;
        long performedBy = 10L;

        BigDecimal balance = new BigDecimal("500.00");
        BigDecimal withdrawAmount = new BigDecimal("600.00");

        BankUserEntity admin = new BankUserEntity();
        admin.setRole("ADMIN");
        admin.setUserId(performedBy);

        AccountEntity account = new AccountEntity();
        account.setBalance(balance);
        account.setAccountId(accountId);
        account.setStatus("APPROVED");

//        act and assert
        when(userRepository.findById(performedBy)).thenReturn(Optional.of(admin));
        when(accountRepository.findByAccountId(accountId)).thenReturn((Optional.of(account)));

        BadRequestException exception = assertThrows(BadRequestException.class, ()->accountService.withdraw(accountId, performedBy, withdrawAmount));

        assertEquals("Insufficient funds", exception.getMessage());

        /** Verify account was not saved due withdrawing more money from your account than you actually have is not allowed.
         * */
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }

    @Test
    @DisplayName("unable to WITHDRAW due user's role not ADMIN")
    public void withdrawNotAdmin() {
        // Arrange
        long accountId = 1L;
        long performedBy = 10L;

        BigDecimal balance = new BigDecimal("500.00");
        BigDecimal withdrawAmount = new BigDecimal("600.00");

        BankUserEntity admin = new BankUserEntity();
        admin.setRole("CUSTOMER");
        admin.setUserId(performedBy);

        AccountEntity account = new AccountEntity();
        account.setBalance(balance);
        account.setAccountId(accountId);
        account.setStatus("APPROVED");

//        act and assert
        when(userRepository.findById(performedBy)).thenReturn(Optional.of(admin));
        when(accountRepository.findByAccountId(accountId)).thenReturn((Optional.of(account)));

        UnauthorizedException exception = assertThrows(UnauthorizedException.class, ()->accountService.withdraw(accountId, performedBy, withdrawAmount));

        assertEquals("You are not authorized to WITHDRAW. Admin only.", exception.getMessage());

        /** Verify account was not saved because only ADMIN user role is allowed this type of action.
         * */
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }

    @Test
    @DisplayName("unable to WITHDRAW due Account's status not APPROVED")
    public void withdrawInvalidAccountStatus() {
        // Arrange
        long accountId = 1L;
        long performedBy = 10L;

        BigDecimal balance = new BigDecimal("500.00");
        BigDecimal withdrawAmount = new BigDecimal("600.00");

        BankUserEntity admin = new BankUserEntity();
        admin.setRole("ADMIN");
        admin.setUserId(performedBy);

        AccountEntity account = new AccountEntity();
        account.setBalance(balance);
        account.setAccountId(accountId);
        account.setStatus("CANCELLED");

//        act and assert
        when(userRepository.findById(performedBy)).thenReturn(Optional.of(admin));
        when(accountRepository.findByAccountId(accountId)).thenReturn((Optional.of(account)));

        BadRequestException exception = assertThrows(BadRequestException.class, ()->accountService.withdraw(accountId, performedBy, withdrawAmount));

        assertEquals("Account status does not allow WITHDRAW", exception.getMessage());

        /** Verify account was not saved because accounts with status not APPROVED are not allowed to do any transactions.
         * */
        verify(accountRepository, never()).save(any(AccountEntity.class));
    }



    /**
     * ONE TEST
     * Testing findByAccountFail from AccountService.
     * **/
    @Test
    @DisplayName("get Account by ID not found")
    public void findAccountByIdFail() {
        // Arrange
        long accountId = 999L;
        when(accountRepository.findByAccountId(accountId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                accountService.getAccountByAccountId(accountId));

        assertEquals("Account not found", exception.getMessage());
    }




}
