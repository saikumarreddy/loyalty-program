package com.loyalty.platform.kafka;

import com.loyalty.platform.domain.redemption.Redemption;
import com.loyalty.platform.kafka.event.RedemptionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedemptionEventProducer {

    private static final String TOPIC = "redemption-events";
    private final KafkaTemplate<String, RedemptionEvent> kafkaTemplate;

    public void publishRedemptionEvent(Redemption redemption) {
        RedemptionEvent event = RedemptionEvent.builder()
                .redemptionId(redemption.getRedemptionId())
                .customerId(redemption.getCustomerId())
                .catalogItemId(redemption.getCatalogItemId())
                .pointsRedeemed(redemption.getPointsRedeemed())
                .status(redemption.getStatus().name())
                .timestamp(LocalDateTime.now())
                .build();

        log.info("Publishing redemption event to Kafka: {}", event.getRedemptionId());
        kafkaTemplate.send(TOPIC, redemption.getCustomerId(), event);
    }
}
