package com.loyalty.platform.controller.v1;

import com.loyalty.platform.domain.redemption.RedemptionCatalog;
import com.loyalty.platform.domain.redemption.RedemptionStatus;
import com.loyalty.platform.dto.RedemptionRequest;
import com.loyalty.platform.dto.RedemptionResponse;
import com.loyalty.platform.service.RedemptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/redemptions")
@RequiredArgsConstructor
@Tag(name = "Redemption Management", description = "APIs for managing point redemptions and catalog")
public class RedemptionController {

    private final RedemptionService redemptionService;

    @GetMapping("/catalog")
    @Operation(summary = "Get redemption catalog", description = "Retrieves all available redemption items")
    public ResponseEntity<List<RedemptionCatalog>> getCatalog() {
        List<RedemptionCatalog> catalog = redemptionService.getCatalog();
        return ResponseEntity.ok(catalog);
    }

    @GetMapping("/catalog/category/{category}")
    @Operation(summary = "Get catalog by category", description = "Retrieves redemption items filtered by category")
    public ResponseEntity<List<RedemptionCatalog>> getCatalogByCategory(@PathVariable String category) {
        List<RedemptionCatalog> catalog = redemptionService.getCatalogByCategory(category);
        return ResponseEntity.ok(catalog);
    }

    @PostMapping
    @Operation(summary = "Create redemption request", description = "Creates a new redemption request and deducts points")
    public ResponseEntity<RedemptionResponse> createRedemption(@Valid @RequestBody RedemptionRequest request) {
        RedemptionResponse response = redemptionService.createRedemption(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{redemptionId}")
    @Operation(summary = "Get redemption by ID", description = "Retrieves redemption details and status")
    public ResponseEntity<RedemptionResponse> getRedemption(@PathVariable String redemptionId) {
        RedemptionResponse response = redemptionService.getRedemption(redemptionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get customer redemptions", description = "Retrieves all redemptions for a customer")
    public ResponseEntity<List<RedemptionResponse>> getCustomerRedemptions(@PathVariable String customerId) {
        List<RedemptionResponse> redemptions = redemptionService.getCustomerRedemptions(customerId);
        return ResponseEntity.ok(redemptions);
    }

    @PutMapping("/{redemptionId}/status")
    @Operation(summary = "Update redemption status", description = "Updates the status of a redemption (Admin)")
    public ResponseEntity<RedemptionResponse> updateRedemptionStatus(
            @PathVariable String redemptionId,
            @RequestParam RedemptionStatus status,
            @RequestParam(required = false) String details) {
        RedemptionResponse response = redemptionService.updateRedemptionStatus(redemptionId, status, details);
        return ResponseEntity.ok(response);
    }
}
