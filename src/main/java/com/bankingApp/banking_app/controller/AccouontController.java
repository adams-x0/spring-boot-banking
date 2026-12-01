package com.bankingApp.banking_app.controller;


import com.bankingApp.banking_app.controller.dto.AccountResponseDTO;
import com.bankingApp.banking_app.controller.dto.BankAccountTransactionDTO;
import com.bankingApp.banking_app.controller.dto.CustomerAccountDTO;
import com.bankingApp.banking_app.controller.dto.ReviewAccountDTO;
import com.bankingApp.banking_app.repository.entity.Account;
import com.bankingApp.banking_app.service.AccountService;
import com.bankingApp.banking_app.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bank/")
public class AccouontController {

    private AccountService accountService;
    private UserService userService;

    public AccouontController(AccountService studentService, UserService userService) {
        this.accountService = studentService;
        this.userService = userService;
    }


    @GetMapping("/customers")
    public ResponseEntity<List<CustomerAccountDTO>> customerWithAccountDetails() {
        List<CustomerAccountDTO> customers =
                userService.findAllCustomersWithAccountsDetails();
        return ResponseEntity.ok(customers);
    }



    @PatchMapping("/accounts/{accountId}/approve")
    public ResponseEntity<AccountResponseDTO> approveAccount(
            @PathVariable long accountId,
            @RequestBody ReviewAccountDTO request) {

        Account account = accountService.approveAccount(
                accountId,
                request.getAdminId()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }


    @PatchMapping("/accounts/{accountId}/deny")
    public ResponseEntity<AccountResponseDTO> denyAccount(
            @PathVariable long accountId,
            @RequestBody ReviewAccountDTO request) {

        Account account = accountService.denyAccount(
                accountId,
                request.getAdminId()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }

    @PatchMapping("/accounts/{accountId}/withdraw")
    public ResponseEntity<AccountResponseDTO> withdraw(
            @PathVariable long accountId,
            @RequestBody BankAccountTransactionDTO request) {

        Account account = accountService.withdraw(
                accountId,
                request.getPerformedBy(),
                request.getAmount()
        );
        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }


    @PatchMapping("/accounts/transfer")
    public ResponseEntity<AccountResponseDTO> transfer(
            @RequestBody BankAccountTransactionDTO request) {

        Account account = accountService.transfer(
                request.getAmount(),
                request.getSourceAccountId(),
                request.getDestinationAccountId(),
                request.getPerformedBy()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }



    @PatchMapping("/accounts/{accountId}/deposit")
    public ResponseEntity<AccountResponseDTO> deposit(
            @PathVariable long accountId,
            @RequestBody BankAccountTransactionDTO request) {

        Account account = accountService.deposit(
                accountId,
                request.getPerformedBy(),
                request.getAmount()
        );

        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }


    @PatchMapping("/accounts/{accountId}/cancel")
    public ResponseEntity<AccountResponseDTO> cancelAccount(
            @PathVariable long accountId,
            @RequestBody ReviewAccountDTO request) {

        Account account = accountService.cancelAccount(
                accountId,
                request.getAdminId()
        );
        return ResponseEntity.ok(AccountResponseDTO.from(account));
    }





}
