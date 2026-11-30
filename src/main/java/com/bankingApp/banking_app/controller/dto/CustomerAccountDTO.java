package com.bankingApp.banking_app.controller.dto;

import lombok.*;

import java.math.BigDecimal;



/**
 * DTO represents the combined result of users table and accounts
 * */


@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAccountDTO {

    private Long userId;
    private String username;
    private String firstName;
    private String role;

    private Long accountId;
    private String accountType;
    private BigDecimal balance;
    private String status;

}
