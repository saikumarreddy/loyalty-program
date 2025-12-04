package com.loyalty.platform.repository;

import com.loyalty.platform.domain.transaction.Transaction;
import com.loyalty.platform.domain.transaction.TransactionType;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {

    Optional<Transaction> findByTransactionId(String transactionId);

    List<Transaction> findByCustomerId(String customerId);

    List<Transaction> findByCustomerIdOrderByTransactionDateDesc(String customerId);

    List<Transaction> findByCustomerIdAndType(String customerId, TransactionType type);

    List<Transaction> findByCustomerIdAndTransactionDateBetween(
            String customerId, LocalDateTime startDate, LocalDateTime endDate);

    List<Transaction> findByTransactionDateBetween(LocalDateTime startDate, LocalDateTime endDate);
}
