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
public class TransactionEvent {

    private String transactionId;
    private String customerId;
    private Double amount;
    private String type;
    private Double pointsEarned;
    private LocalDateTime timestamp;
}
