package com.bankingApp.banking_app.service;

import com.bankingApp.banking_app.controller.dto.CustomerAccountDTO;
import com.bankingApp.banking_app.exception.ResourceNotFoundException;
import com.bankingApp.banking_app.repository.UserRepository;
import com.bankingApp.banking_app.repository.entity.BankUserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**TASK 1 - JT
     * only EMPLOYEE user type can and is permitted from performing this action.
     * Employees of the bank should be able to view all of their customers' information.
     *  Personal information
     *  Account information
     *  Account balances
     * */
    public List<CustomerAccountDTO> findAllCustomersWithAccountsDetails() {
        return userRepository.findAllCustomersWithAccountsDetails();
    }




    /**
     * HELPER METHODs
     * */
    public BankUserEntity getUserByUserId(long userId) {
        return userRepository.getUserByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }
}

