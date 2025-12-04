package com.loyalty.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsBalanceResponse {

    private String customerId;
    private Double currentBalance;
    private Double lifetimeEarned;
    private Double lifetimeRedeemed;
    private Double lifetimeExpired;
}
