package com.loyalty.platform.dto;

import com.loyalty.platform.domain.redemption.RedemptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionResponse {

    private String redemptionId;
    private String customerId;
    private String catalogItemId;
    private String itemName;
    private Double pointsRedeemed;
    private RedemptionStatus status;
    private String rejectionReason;
    private String fulfillmentDetails;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime fulfilledAt;
}
