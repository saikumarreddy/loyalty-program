package com.loyalty.platform.service;

import com.loyalty.platform.domain.customer.Customer;
import com.loyalty.platform.domain.transaction.Transaction;
import com.loyalty.platform.domain.transaction.TransactionType;
import com.loyalty.platform.dto.TransactionRequest;
import com.loyalty.platform.dto.TransactionResponse;
import com.loyalty.platform.exception.CustomerNotFoundException;
import com.loyalty.platform.kafka.TransactionEventProducer;
import com.loyalty.platform.repository.CustomerRepository;
import com.loyalty.platform.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final TransactionEventProducer transactionEventProducer;

    @Value("${loyalty.transaction.points-per-dollar:10}")
    private int pointsPerDollar;

    @Transactional
    public TransactionResponse createTransaction(TransactionRequest request) {
        log.info("Creating transaction for customer: {}", request.getCustomerId());

        // Verify customer exists
        Customer customer = customerRepository.findByCustomerId(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with ID: " + request.getCustomerId()));

        // Calculate points based on transaction type and customer tier
        Double pointsEarned = calculatePoints(request.getAmount(), request.getType(), customer);

        // Generate unique transaction ID
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .transactionId(transactionId)
                .customerId(request.getCustomerId())
                .amount(request.getAmount())
                .type(request.getType())
                .pointsEarned(pointsEarned)
                .description(request.getDescription())
                .merchantName(request.getMerchantName())
                .category(request.getCategory())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created with ID: {}, Points earned: {}", transactionId, pointsEarned);

        // Publish transaction event to Kafka
        transactionEventProducer.publishTransactionEvent(savedTransaction);

        return mapToResponse(savedTransaction);
    }

    public TransactionResponse getTransaction(String transactionId) {
        log.debug("Fetching transaction with ID: {}", transactionId);
        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found with ID: " + transactionId));
        return mapToResponse(transaction);
    }

    public List<TransactionResponse> getCustomerTransactions(String customerId) {
        log.debug("Fetching transactions for customer: {}", customerId);
        return transactionRepository.findByCustomerIdOrderByTransactionDateDesc(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> getCustomerTransactionsByType(String customerId, TransactionType type) {
        log.debug("Fetching {} transactions for customer: {}", type, customerId);
        return transactionRepository.findByCustomerIdAndType(customerId, type).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> getCustomerTransactionsByDateRange(
            String customerId, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Fetching transactions for customer: {} between {} and {}", customerId, startDate, endDate);
        return transactionRepository.findByCustomerIdAndTransactionDateBetween(customerId, startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Double calculatePoints(Double amount, TransactionType type, Customer customer) {
        if (type == TransactionType.REFUND) {
            return 0.0; // No points for refunds
        }

        if (type == TransactionType.ADJUSTMENT) {
            return amount; // For adjustments, amount is the points directly
        }

        // For purchases: amount * points-per-dollar * tier-multiplier
        double basePoints = amount * pointsPerDollar;
        double multiplier = customer.getTier().getMultiplier();
        return Math.round(basePoints * multiplier * 100.0) / 100.0; // Round to 2 decimal places
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .customerId(transaction.getCustomerId())
                .amount(transaction.getAmount())
                .type(transaction.getType())
                .pointsEarned(transaction.getPointsEarned())
                .description(transaction.getDescription())
                .merchantName(transaction.getMerchantName())
                .category(transaction.getCategory())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }
}
