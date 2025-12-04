package com.loyalty.platform.controller.v1;

import com.loyalty.platform.domain.rewards.PointsTransaction;
import com.loyalty.platform.dto.PointsBalanceResponse;
import com.loyalty.platform.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/points")
@RequiredArgsConstructor
@Tag(name = "Points Management", description = "APIs for managing customer reward points and balances")
public class PointsController {

    private final PointsService pointsService;

    @GetMapping("/customer/{customerId}/balance")
    @Operation(summary = "Get points balance", description = "Retrieves current points balance and lifetime statistics")
    public ResponseEntity<PointsBalanceResponse> getBalance(@PathVariable String customerId) {
        PointsBalanceResponse response = pointsService.getBalance(customerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}/history")
    @Operation(summary = "Get points transaction history", description = "Retrieves all points transactions for a customer")
    public ResponseEntity<List<PointsTransaction>> getTransactionHistory(@PathVariable String customerId) {
        List<PointsTransaction> history = pointsService.getTransactionHistory(customerId);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/adjust")
    @Operation(summary = "Adjust points (Admin)", description = "Manually adjust customer points balance")
    public ResponseEntity<Void> adjustPoints(
            @RequestParam String customerId,
            @RequestParam Double points,
            @RequestParam String reason) {
        pointsService.adjustPoints(customerId, points, reason);
        return ResponseEntity.ok().build();
    }
}
