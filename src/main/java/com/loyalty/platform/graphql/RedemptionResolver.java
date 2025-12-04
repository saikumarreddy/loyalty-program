package com.loyalty.platform.graphql;

import com.loyalty.platform.domain.redemption.RedemptionCatalog;
import com.loyalty.platform.domain.redemption.RedemptionStatus;
import com.loyalty.platform.dto.RedemptionRequest;
import com.loyalty.platform.dto.RedemptionResponse;
import com.loyalty.platform.service.RedemptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class RedemptionResolver {

    private final RedemptionService redemptionService;

    @QueryMapping
    public RedemptionResponse redemption(@Argument String redemptionId) {
        return redemptionService.getRedemption(redemptionId);
    }

    @QueryMapping
    public List<RedemptionResponse> customerRedemptions(@Argument String customerId) {
        return redemptionService.getCustomerRedemptions(customerId);
    }

    @QueryMapping
    public List<RedemptionCatalog> redemptionCatalog() {
        return redemptionService.getCatalog();
    }

    @MutationMapping
    public RedemptionResponse createRedemption(@Argument RedemptionRequest input) {
        return redemptionService.createRedemption(input);
    }

    @MutationMapping
    public RedemptionResponse updateRedemptionStatus(
            @Argument String redemptionId,
            @Argument RedemptionStatus status,
            @Argument String details) {
        return redemptionService.updateRedemptionStatus(redemptionId, status, details);
    }
}
