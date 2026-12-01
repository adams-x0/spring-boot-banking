package com.bankingApp.banking_app.controller.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BankAccountTransactionDTO {
    private Long performedBy;
    private BigDecimal amount;
    private Long sourceAccountId;
    private Long destinationAccountId;

}