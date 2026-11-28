package com.bankingApp.banking_app;


import com.bankingApp.banking_app.repository.entity.User;
import com.bankingApp.banking_app.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import java.util.List;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        ApplicationContext ctx = SpringApplication.run(Main.class, args);

//        testing the user service layer retrieving data from database correctly.
        UserService userService = ctx.getBean(UserService.class);

        List<User> users = userService.getAllUsers();

        for(User x: users) {
            System.out.println(x);
        }
    }
}