package com.loyalty.platform.domain.rewards;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsTransaction {

    private String transactionId;
    private PointsTransactionType type;
    private Double points;
    private String description;
    private String referenceId; // Reference to transaction or redemption
    private LocalDateTime transactionDate;
    private LocalDateTime expirationDate;
}
