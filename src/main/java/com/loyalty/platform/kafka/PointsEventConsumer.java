package com.loyalty.platform.kafka;

import com.loyalty.platform.kafka.event.PointsIssuedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PointsEventConsumer {

    @KafkaListener(topics = "points-issued", groupId = "loyalty-program-group")
    public void consumePointsIssuedEvent(PointsIssuedEvent event) {
        log.info("Received points issued event: {} points for customer {}", event.getPoints(), event.getCustomerId());

        try {
            // This can be used for notifications, analytics, or other downstream processing
            // For now, just logging the event
            log.info("Points issued event processed successfully");
        } catch (Exception e) {
            log.error("Error processing points issued event for customer: {}", event.getCustomerId(), e);
        }
    }
}
