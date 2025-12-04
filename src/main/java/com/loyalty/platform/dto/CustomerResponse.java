package com.loyalty.platform.dto;

import com.loyalty.platform.domain.customer.CustomerStatus;
import com.loyalty.platform.domain.customer.CustomerTier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

    private String customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private CustomerTier tier;
    private CustomerStatus status;
    private Double totalPointsEarned;
    private Double totalPointsRedeemed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
