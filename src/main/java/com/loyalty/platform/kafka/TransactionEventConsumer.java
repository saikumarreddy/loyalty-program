package com.loyalty.platform.kafka;

import com.loyalty.platform.kafka.event.TransactionEvent;
import com.loyalty.platform.service.PointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {

    private final PointsService pointsService;

    @KafkaListener(topics = "transaction-events", groupId = "loyalty-program-group")
    public void consumeTransactionEvent(TransactionEvent event) {
        log.info("Received transaction event: {}", event.getTransactionId());

        try {
            // Issue points to customer based on transaction
            if (event.getPointsEarned() != null && event.getPointsEarned() > 0) {
                pointsService.issuePoints(
                        event.getCustomerId(),
                        event.getPointsEarned(),
                        event.getTransactionId(),
                        "Transaction: " + event.getType());
                log.info("Points issued successfully for transaction: {}", event.getTransactionId());
            }
        } catch (Exception e) {
            log.error("Error processing transaction event: {}", event.getTransactionId(), e);
            // In production, implement retry logic or dead letter queue
        }
    }
}
