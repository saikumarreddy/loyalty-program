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
public class PointsIssuedEvent {

    private String customerId;
    private Double points;
    private String referenceId;
    private LocalDateTime timestamp;
}
