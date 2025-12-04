package com.loyalty.platform.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionEvent {

    private String redemptionId;
    private String customerId;
    private String catalogItemId;
    private Double pointsRedeemed;
    private String status;
    private LocalDateTime timestamp;
}
