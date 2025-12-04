package com.loyalty.platform.service;

import com.loyalty.platform.domain.rewards.PointsLedger;
import com.loyalty.platform.domain.rewards.PointsTransaction;
import com.loyalty.platform.domain.rewards.PointsTransactionType;
import com.loyalty.platform.dto.PointsBalanceResponse;
import com.loyalty.platform.exception.CustomerNotFoundException;
import com.loyalty.platform.exception.InsufficientPointsException;
import com.loyalty.platform.kafka.PointsEventProducer;
import com.loyalty.platform.repository.CustomerRepository;
import com.loyalty.platform.repository.PointsLedgerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PointsService {

    private final PointsLedgerRepository pointsLedgerRepository;
    private final CustomerRepository customerRepository;
    private final PointsEventProducer pointsEventProducer;
    private final CustomerService customerService;

    @Value("${loyalty.points.expiration-days:365}")
    private int expirationDays;

    @Transactional
    public void issuePoints(String customerId, Double points, String referenceId, String description) {
        log.info("Issuing {} points to customer: {}", points, customerId);

        // Verify customer exists
        if (!customerRepository.existsByCustomerId(customerId)) {
            throw new CustomerNotFoundException("Customer not found with ID: " + customerId);
        }

        // Get or create ledger
        PointsLedger ledger = pointsLedgerRepository.findByCustomerId(customerId)
                .orElseGet(() -> createNewLedger(customerId));

        // Create points transaction
        LocalDateTime now = LocalDateTime.now();
        PointsTransaction transaction = PointsTransaction.builder()
                .transactionId(referenceId)
                .type(PointsTransactionType.EARNED)
                .points(points)
                .description(description)
                .referenceId(referenceId)
                .transactionDate(now)
                .expirationDate(now.plusDays(expirationDays))
                .build();

        // Update ledger
        ledger.addTransaction(transaction);
        ledger.setCurrentBalance(ledger.getCurrentBalance() + points);
        ledger.setLifetimeEarned(ledger.getLifetimeEarned() + points);

        pointsLedgerRepository.save(ledger);

        // Update customer total points earned
        customerService.updatePointsEarned(customerId, points);

        // Publish points issued event
        pointsEventProducer.publishPointsIssuedEvent(customerId, points, referenceId);

        log.info("Points issued successfully. New balance: {}", ledger.getCurrentBalance());
    }

    @Transactional
    public void redeemPoints(String customerId, Double points, String referenceId, String description) {
        log.info("Redeeming {} points for customer: {}", points, customerId);

        PointsLedger ledger = pointsLedgerRepository.findByCustomerId(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException("Points ledger not found for customer: " + customerId));

        // Check sufficient balance
        if (ledger.getCurrentBalance() < points) {
            throw new InsufficientPointsException(
                    String.format("Insufficient points. Available: %.2f, Required: %.2f",
                            ledger.getCurrentBalance(), points));
        }

        // Create redemption transaction
        PointsTransaction transaction = PointsTransaction.builder()
                .transactionId(referenceId)
                .type(PointsTransactionType.REDEEMED)
                .points(-points) // Negative for redemption
                .description(description)
                .referenceId(referenceId)
                .transactionDate(LocalDateTime.now())
                .build();

        // Update ledger
        ledger.addTransaction(transaction);
        ledger.setCurrentBalance(ledger.getCurrentBalance() - points);
        ledger.setLifetimeRedeemed(ledger.getLifetimeRedeemed() + points);

        pointsLedgerRepository.save(ledger);

        // Update customer total points redeemed
        customerService.updatePointsRedeemed(customerId, points);

        log.info("Points redeemed successfully. New balance: {}", ledger.getCurrentBalance());
    }

    @Transactional
    public void adjustPoints(String customerId, Double points, String reason) {
        log.info("Adjusting points for customer: {} by {} ({})", customerId, points, reason);

        PointsLedger ledger = pointsLedgerRepository.findByCustomerId(customerId)
                .orElseGet(() -> createNewLedger(customerId));

        PointsTransaction transaction = PointsTransaction.builder()
                .transactionId("ADJ-" + System.currentTimeMillis())
                .type(PointsTransactionType.ADJUSTED)
                .points(points)
                .description(reason)
                .transactionDate(LocalDateTime.now())
                .build();

        ledger.addTransaction(transaction);
        ledger.setCurrentBalance(ledger.getCurrentBalance() + points);

        if (points > 0) {
            ledger.setLifetimeEarned(ledger.getLifetimeEarned() + points);
        }

        pointsLedgerRepository.save(ledger);
        log.info("Points adjusted successfully. New balance: {}", ledger.getCurrentBalance());
    }

    public PointsBalanceResponse getBalance(String customerId) {
        log.debug("Fetching points balance for customer: {}", customerId);

        PointsLedger ledger = pointsLedgerRepository.findByCustomerId(customerId)
                .orElseGet(() -> createNewLedger(customerId));

        return PointsBalanceResponse.builder()
                .customerId(customerId)
                .currentBalance(ledger.getCurrentBalance())
                .lifetimeEarned(ledger.getLifetimeEarned())
                .lifetimeRedeemed(ledger.getLifetimeRedeemed())
                .lifetimeExpired(ledger.getLifetimeExpired())
                .build();
    }

    public List<PointsTransaction> getTransactionHistory(String customerId) {
        log.debug("Fetching points transaction history for customer: {}", customerId);

        PointsLedger ledger = pointsLedgerRepository.findByCustomerId(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException("Points ledger not found for customer: " + customerId));

        return ledger.getTransactions();
    }

    private PointsLedger createNewLedger(String customerId) {
        log.info("Creating new points ledger for customer: {}", customerId);
        return PointsLedger.builder()
                .customerId(customerId)
                .currentBalance(0.0)
                .lifetimeEarned(0.0)
                .lifetimeRedeemed(0.0)
                .lifetimeExpired(0.0)
                .build();
    }
}
