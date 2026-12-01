package com.bankingApp.banking_app.controller;


import com.bankingApp.banking_app.controller.dto.AccountResponseDTO;
import com.bankingApp.banking_app.controller.dto.BankAccountTransactionDTO;
import com.bankingApp.banking_app.controller.dto.CustomerAccountDTO;
import com.bankingApp.banking_app.controller.dto.ReviewAccountDTO;
import com.bankingApp.banking_app.repository.entity.AccountEntity;
import com.bankingApp.banking_app.service.AccountService;
import com.bankingApp.banking_app.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bank/")
public class AccountController {

    private AccountService accountService;
    private UserService userService;

    public AccountController(AccountService studentService, UserService userService) {
        this.accountService = studentService;
        this.userService = userService;
    }


    @GetMapping("/customers")
    public ResponseEntity<List<CustomerAccountDTO>> customerWithAccountDetails() {
        List<CustomerAccountDTO> customers =
                userService.findAllCustomersWithAccountsDetails();
        return ResponseEntity.ok(customers);
    }



    @PostMapping("/accounts/{accountId}/approve")
    public ResponseEntity<AccountResponseDTO> approveAccount(
            @PathVariable long accountId,
            @RequestBody ReviewAccountDTO request) {

        AccountEntity account = accountService.approveAccount(
                accountId,
                request.getAdminId()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }


    @PostMapping("/accounts/{accountId}/deny")
    public ResponseEntity<AccountResponseDTO> denyAccount(
            @PathVariable long accountId,
            @RequestBody ReviewAccountDTO request) {

        AccountEntity account = accountService.denyAccount(
                accountId,
                request.getAdminId()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }

    @PostMapping("/accounts/{accountId}/withdraw")
    public ResponseEntity<AccountResponseDTO> withdraw(
            @PathVariable long accountId,
            @RequestBody BankAccountTransactionDTO request) {

        AccountEntity account = accountService.withdraw(
                accountId,
                request.getPerformedBy(),
                request.getAmount()
        );
        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }


    @PostMapping("/accounts/transfer")
    public ResponseEntity<AccountResponseDTO> transfer(
            @RequestBody BankAccountTransactionDTO request) {

        AccountEntity account = accountService.transfer(
                request.getAmount(),
                request.getSourceAccountId(),
                request.getDestinationAccountId(),
                request.getPerformedBy()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }



    @PostMapping("/accounts/{accountId}/deposit")
    public ResponseEntity<AccountResponseDTO> deposit(
            @PathVariable long accountId,
            @RequestBody BankAccountTransactionDTO request) {

        AccountEntity account = accountService.deposit(
                accountId,
                request.getPerformedBy(),
                request.getAmount()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }


    @PostMapping("/accounts/{accountId}/cancel")
    public ResponseEntity<AccountResponseDTO> cancelAccount(
            @PathVariable long accountId,
            @RequestBody ReviewAccountDTO request) {

        AccountEntity account = accountService.cancelAccount(
                accountId,
                request.getAdminId()
        );
        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }





}
