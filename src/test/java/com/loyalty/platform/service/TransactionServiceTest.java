package com.loyalty.platform.service;

import com.loyalty.platform.domain.customer.Customer;
import com.loyalty.platform.domain.customer.CustomerTier;
import com.loyalty.platform.domain.transaction.Transaction;
import com.loyalty.platform.domain.transaction.TransactionType;
import com.loyalty.platform.dto.TransactionRequest;
import com.loyalty.platform.dto.TransactionResponse;
import com.loyalty.platform.exception.CustomerNotFoundException;
import com.loyalty.platform.kafka.TransactionEventProducer;
import com.loyalty.platform.repository.CustomerRepository;
import com.loyalty.platform.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionEventProducer transactionEventProducer;

    @InjectMocks
    private TransactionService transactionService;

    private Customer customer;
    private TransactionRequest transactionRequest;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        // Set the points-per-dollar configuration
        ReflectionTestUtils.setField(transactionService, "pointsPerDollar", 10);

        customer = Customer.builder()
                .customerId("CUST-12345678")
                .firstName("John")
                .lastName("Doe")
                .tier(CustomerTier.BRONZE)
                .build();

        transactionRequest = TransactionRequest.builder()
                .customerId("CUST-12345678")
                .amount(100.0)
                .type(TransactionType.PURCHASE)
                .merchantName("Amazon")
                .build();

        transaction = Transaction.builder()
                .transactionId("TXN-123456789012")
                .customerId("CUST-12345678")
                .amount(100.0)
                .type(TransactionType.PURCHASE)
                .pointsEarned(1000.0)
                .merchantName("Amazon")
                .build();
    }

    @Test
    void createTransaction_Purchase_CalculatesPointsCorrectly() {
        // Arrange
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.of(customer));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        doNothing().when(transactionEventProducer).publishTransactionEvent(any(Transaction.class));

        // Act
        TransactionResponse response = transactionService.createTransaction(transactionRequest);

        // Assert
        assertNotNull(response);
        assertEquals(100.0, response.getAmount());
        assertEquals(TransactionType.PURCHASE, response.getType());
        // BRONZE tier: 100 * 10 * 1.0 = 1000 points
        assertEquals(1000.0, response.getPointsEarned());

        verify(customerRepository, times(1)).findByCustomerId(anyString());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(transactionEventProducer, times(1)).publishTransactionEvent(any(Transaction.class));
    }

    @Test
    void createTransaction_SilverTier_AppliesMultiplier() {
        // Arrange
        customer.setTier(CustomerTier.SILVER); // 1.5x multiplier
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.of(customer));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction saved = invocation.getArgument(0);
            // SILVER tier: 100 * 10 * 1.5 = 1500 points
            assertEquals(1500.0, saved.getPointsEarned());
            return saved;
        });
        doNothing().when(transactionEventProducer).publishTransactionEvent(any(Transaction.class));

        // Act
        transactionService.createTransaction(transactionRequest);

        // Assert
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void createTransaction_Refund_NoPointsEarned() {
        // Arrange
        transactionRequest.setType(TransactionType.REFUND);
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.of(customer));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction saved = invocation.getArgument(0);
            assertEquals(0.0, saved.getPointsEarned());
            return saved;
        });
        doNothing().when(transactionEventProducer).publishTransactionEvent(any(Transaction.class));

        // Act
        transactionService.createTransaction(transactionRequest);

        // Assert
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void createTransaction_CustomerNotFound_ThrowsException() {
        // Arrange
        when(customerRepository.findByCustomerId(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CustomerNotFoundException.class, () -> transactionService.createTransaction(transactionRequest));

        verify(customerRepository, times(1)).findByCustomerId(anyString());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void getTransaction_Success() {
        // Arrange
        when(transactionRepository.findByTransactionId(anyString())).thenReturn(Optional.of(transaction));

        // Act
        TransactionResponse response = transactionService.getTransaction("TXN-123456789012");

        // Assert
        assertNotNull(response);
        assertEquals("TXN-123456789012", response.getTransactionId());
        assertEquals(100.0, response.getAmount());

        verify(transactionRepository, times(1)).findByTransactionId(anyString());
    }
}
