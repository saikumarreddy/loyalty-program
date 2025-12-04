package com.loyalty.platform.service;

import com.loyalty.platform.domain.customer.Customer;
import com.loyalty.platform.domain.customer.CustomerStatus;
import com.loyalty.platform.domain.customer.CustomerTier;
import com.loyalty.platform.dto.CustomerRegistrationRequest;
import com.loyalty.platform.dto.CustomerResponse;
import com.loyalty.platform.exception.CustomerNotFoundException;
import com.loyalty.platform.exception.DuplicateCustomerException;
import com.loyalty.platform.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRegistrationRequest registrationRequest;
    private Customer customer;

    @BeforeEach
    void setUp() {
        registrationRequest = CustomerRegistrationRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+1-555-0101")
                .tier(CustomerTier.BRONZE)
                .build();

        customer = Customer.builder()
                .id("1")
                .customerId("CUST-12345678")
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+1-555-0101")
                .tier(CustomerTier.BRONZE)
                .status(CustomerStatus.ACTIVE)
                .totalPointsEarned(0.0)
                .totalPointsRedeemed(0.0)
                .build();
    }

    @Test
    void registerCustomer_Success() {
        // Arrange
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // Act
        CustomerResponse response = customerService.registerCustomer(registrationRequest);

        // Assert
        assertNotNull(response);
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("john.doe@example.com", response.getEmail());
        assertEquals(CustomerTier.BRONZE, response.getTier());
        assertEquals(CustomerStatus.ACTIVE, response.getStatus());

        verify(customerRepository, times(1)).existsByEmail(anyString());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void registerCustomer_DuplicateEmail_ThrowsException() {
        // Arrange
        when(customerRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateCustomerException.class, () -> customerService.registerCustomer(registrationRequest));

        verify(customerRepository, times(1)).existsByEmail(anyString());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomer_Success() {
        // Arrange
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.of(customer));

        // Act
        CustomerResponse response = customerService.getCustomer("CUST-12345678");

        // Assert
        assertNotNull(response);
        assertEquals("CUST-12345678", response.getCustomerId());
        assertEquals("John", response.getFirstName());

        verify(customerRepository, times(1)).findByCustomerId(anyString());
    }

    @Test
    void getCustomer_NotFound_ThrowsException() {
        // Arrange
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomer("INVALID-ID"));

        verify(customerRepository, times(1)).findByCustomerId(anyString());
    }

    @Test
    void updateCustomerTier_Success() {
        // Arrange
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // Act
        CustomerResponse response = customerService.updateCustomerTier("CUST-12345678", CustomerTier.GOLD);

        // Assert
        assertNotNull(response);
        verify(customerRepository, times(1)).findByCustomerId(anyString());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void updatePointsEarned_Success() {
        // Arrange
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // Act
        customerService.updatePointsEarned("CUST-12345678", 100.0);

        // Assert
        verify(customerRepository, times(1)).findByCustomerId(anyString());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }
}
