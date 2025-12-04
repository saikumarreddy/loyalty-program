package com.loyalty.platform.kafka;

import com.loyalty.platform.kafka.event.RedemptionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedemptionEventConsumer {

    @KafkaListener(topics = "redemption-events", groupId = "loyalty-program-group")
    public void consumeRedemptionEvent(RedemptionEvent event) {
        log.info("Received redemption event: {}", event.getRedemptionId());

        try {
            // This can be used for fulfillment processing, notifications, or analytics
            // In a real system, this might trigger external fulfillment systems
            log.info("Redemption event processed: {} points redeemed by customer {}",
                    event.getPointsRedeemed(), event.getCustomerId());
        } catch (Exception e) {
            log.error("Error processing redemption event: {}", event.getRedemptionId(), e);
        }
    }
}
