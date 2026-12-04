package com.bankingApp.banking_app.service;

import com.bankingApp.banking_app.exception.ResourceNotFoundException;
import com.bankingApp.banking_app.repository.UserRepository;
import com.bankingApp.banking_app.repository.entity.BankUserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.bankingApp.banking_app.controller.dto.CustomerAccountDTO;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {


    @Mock
    UserRepository userRepository;


    @InjectMocks
    private UserService userService;



    @Test
    @DisplayName("Bank User found success")
    public void findUserSuccess() {
        long userId = 1L;

        BankUserEntity expected = new BankUserEntity(
                "jeff", userId, OffsetDateTime.now(), "john@example.com", "ADMIN","bezos", "hashedpassword123","jeffbezos"
        );

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(expected));

        BankUserEntity actual = userService.getUserByUserId(userId);
        assertEquals(expected, actual);
    }



    @Test
    @DisplayName("User not found given their ID")
    public void findUserFail() {

        // Arrange
        long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> userService.getUserByUserId(userId));

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void customerViewIncludesLastNameAndEmail() {
        CustomerAccountDTO customer = new CustomerAccountDTO(
                1L,
                "customer_one",
                "Test",
                "Customer",
                "customer.one@example.com",
                "CUSTOMER",
                10L,
                "INDIVIDUAL",
                new BigDecimal("125.50"),
                "APPROVED"
        );

        when(userRepository.findAllCustomersWithAccountsDetails())
                .thenReturn(List.of(customer));

        var result = userService.findAllCustomersWithAccountsDetails();

        assertEquals(1, result.size());
        assertEquals("Customer", result.get(0).getLastName());
        assertEquals(
                "customer.one@example.com",
                result.get(0).getEmail()
        );
        assertEquals(
                new BigDecimal("125.50"),
                result.get(0).getBalance()
        );

        verify(userRepository).findAllCustomersWithAccountsDetails();
    }

    @Test
    void customerWithoutAccountRemainsInResponse() {
        CustomerAccountDTO customer = new CustomerAccountDTO(
                1L,
                "customer_one",
                "Test",
                "Customer",
                "customer.one@example.com",
                "CUSTOMER",
                null,
                null,
                null,
                null
        );

        when(userRepository.findAllCustomersWithAccountsDetails())
                .thenReturn(List.of(customer));

        var result = userService.findAllCustomersWithAccountsDetails();

        assertEquals(1, result.size());
        assertEquals(
                "customer.one@example.com",
                result.get(0).getEmail()
        );
        assertNull(result.get(0).getAccountId());
        assertNull(result.get(0).getBalance());

        verify(userRepository).findAllCustomersWithAccountsDetails();
    }

    @Test
    void returnsEmptyCustomerList() {
        when(userRepository.findAllCustomersWithAccountsDetails())
                .thenReturn(List.of());

        var result = userService.findAllCustomersWithAccountsDetails();

        assertTrue(result.isEmpty());

        verify(userRepository).findAllCustomersWithAccountsDetails();
    }


}
