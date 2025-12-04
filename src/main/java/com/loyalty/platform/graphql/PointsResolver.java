package com.loyalty.platform.graphql;

import com.loyalty.platform.domain.rewards.PointsTransaction;
import com.loyalty.platform.dto.PointsBalanceResponse;
import com.loyalty.platform.service.PointsService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PointsResolver {

    private final PointsService pointsService;

    @QueryMapping
    public PointsBalanceResponse pointsBalance(@Argument String customerId) {
        return pointsService.getBalance(customerId);
    }

    @QueryMapping
    public List<PointsTransaction> pointsHistory(@Argument String customerId) {
        return pointsService.getTransactionHistory(customerId);
    }
}
