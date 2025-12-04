package com.loyalty.platform.domain.redemption;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "redemptions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Redemption {

    @Id
    private String id;

    @Indexed(unique = true)
    private String redemptionId;

    @Indexed
    private String customerId;

    private String catalogItemId;

    private String itemName;

    private Double pointsRedeemed;

    @Indexed
    private RedemptionStatus status;

    private String rejectionReason;

    private String fulfillmentDetails;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private LocalDateTime fulfilledAt;
}
