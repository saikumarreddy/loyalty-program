package com.loyalty.platform.controller.v1;

import com.loyalty.platform.domain.transaction.TransactionType;
import com.loyalty.platform.dto.TransactionRequest;
import com.loyalty.platform.dto.TransactionResponse;
import com.loyalty.platform.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transaction Management", description = "APIs for processing transactions and calculating reward points")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Create a new transaction", description = "Records a transaction and calculates reward points")
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = transactionService.createTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{transactionId}")
    @Operation(summary = "Get transaction by ID", description = "Retrieves transaction details")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String transactionId) {
        TransactionResponse response = transactionService.getTransaction(transactionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get customer transactions", description = "Retrieves all transactions for a customer")
    public ResponseEntity<List<TransactionResponse>> getCustomerTransactions(@PathVariable String customerId) {
        List<TransactionResponse> transactions = transactionService.getCustomerTransactions(customerId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/customer/{customerId}/type/{type}")
    @Operation(summary = "Get customer transactions by type", description = "Retrieves transactions filtered by type")
    public ResponseEntity<List<TransactionResponse>> getCustomerTransactionsByType(
            @PathVariable String customerId,
            @PathVariable TransactionType type) {
        List<TransactionResponse> transactions = transactionService.getCustomerTransactionsByType(customerId, type);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/customer/{customerId}/date-range")
    @Operation(summary = "Get customer transactions by date range", description = "Retrieves transactions within a date range")
    public ResponseEntity<List<TransactionResponse>> getCustomerTransactionsByDateRange(
            @PathVariable String customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<TransactionResponse> transactions = transactionService.getCustomerTransactionsByDateRange(
                customerId, startDate, endDate);
        return ResponseEntity.ok(transactions);
    }
}
