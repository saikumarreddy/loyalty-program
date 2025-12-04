package com.loyalty.platform.kafka;

import com.loyalty.platform.domain.transaction.Transaction;
import com.loyalty.platform.kafka.event.TransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventProducer {

    private static final String TOPIC = "transaction-events";
    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    public void publishTransactionEvent(Transaction transaction) {
        TransactionEvent event = TransactionEvent.builder()
                .transactionId(transaction.getTransactionId())
                .customerId(transaction.getCustomerId())
                .amount(transaction.getAmount())
                .type(transaction.getType().name())
                .pointsEarned(transaction.getPointsEarned())
                .timestamp(LocalDateTime.now())
                .build();

        log.info("Publishing transaction event to Kafka: {}", event.getTransactionId());
        kafkaTemplate.send(TOPIC, transaction.getCustomerId(), event);
    }
}
