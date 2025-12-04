package com.loyalty.platform.dto;

import com.loyalty.platform.domain.transaction.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private String transactionId;
    private String customerId;
    private Double amount;
    private TransactionType type;
    private Double pointsEarned;
    private String description;
    private String merchantName;
    private String category;
    private LocalDateTime transactionDate;
}
