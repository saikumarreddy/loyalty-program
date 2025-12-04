package com.loyalty.platform.kafka;

import com.loyalty.platform.kafka.event.PointsIssuedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class PointsEventProducer {

    private static final String TOPIC = "points-issued";
    private final KafkaTemplate<String, PointsIssuedEvent> kafkaTemplate;

    public void publishPointsIssuedEvent(String customerId, Double points, String referenceId) {
        PointsIssuedEvent event = PointsIssuedEvent.builder()
                .customerId(customerId)
                .points(points)
                .referenceId(referenceId)
                .timestamp(LocalDateTime.now())
                .build();

        log.info("Publishing points issued event to Kafka: {} points for customer {}", points, customerId);
        kafkaTemplate.send(TOPIC, customerId, event);
    }
}
