package com.bankingApp.banking_app.service;

import com.bankingApp.banking_app.repository.UserRepository;
import com.bankingApp.banking_app.repository.entity.User;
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

//    get all users from db no matter their role.
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }


}
