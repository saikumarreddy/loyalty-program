package com.loyalty.platform.service;

import com.loyalty.platform.domain.redemption.Redemption;
import com.loyalty.platform.domain.redemption.RedemptionCatalog;
import com.loyalty.platform.domain.redemption.RedemptionStatus;
import com.loyalty.platform.dto.RedemptionRequest;
import com.loyalty.platform.dto.RedemptionResponse;
import com.loyalty.platform.exception.InsufficientPointsException;
import com.loyalty.platform.kafka.RedemptionEventProducer;
import com.loyalty.platform.repository.RedemptionCatalogRepository;
import com.loyalty.platform.repository.RedemptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedemptionService {

    private final RedemptionRepository redemptionRepository;
    private final RedemptionCatalogRepository catalogRepository;
    private final PointsService pointsService;
    private final RedemptionEventProducer redemptionEventProducer;

    @Transactional
    public RedemptionResponse createRedemption(RedemptionRequest request) {
        log.info("Creating redemption for customer: {}", request.getCustomerId());

        // Verify catalog item exists and is available
        RedemptionCatalog catalogItem = catalogRepository.findByCatalogItemId(request.getCatalogItemId())
                .orElseThrow(() -> new RuntimeException("Catalog item not found: " + request.getCatalogItemId()));

        if (!catalogItem.getAvailable()) {
            throw new RuntimeException("Catalog item is not available: " + catalogItem.getName());
        }

        // Verify points match catalog cost
        if (!request.getPointsToRedeem().equals(catalogItem.getPointsCost())) {
            throw new RuntimeException(
                    String.format("Points mismatch. Required: %.2f, Provided: %.2f",
                            catalogItem.getPointsCost(), request.getPointsToRedeem()));
        }

        // Check customer has sufficient points
        var balance = pointsService.getBalance(request.getCustomerId());
        if (balance.getCurrentBalance() < request.getPointsToRedeem()) {
            throw new InsufficientPointsException(
                    String.format("Insufficient points. Available: %.2f, Required: %.2f",
                            balance.getCurrentBalance(), request.getPointsToRedeem()));
        }

        // Generate redemption ID
        String redemptionId = "RED-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        // Create redemption
        Redemption redemption = Redemption.builder()
                .redemptionId(redemptionId)
                .customerId(request.getCustomerId())
                .catalogItemId(request.getCatalogItemId())
                .itemName(catalogItem.getName())
                .pointsRedeemed(request.getPointsToRedeem())
                .status(RedemptionStatus.PENDING)
                .build();

        Redemption savedRedemption = redemptionRepository.save(redemption);

        // Redeem points from customer's ledger
        pointsService.redeemPoints(
                request.getCustomerId(),
                request.getPointsToRedeem(),
                redemptionId,
                "Redemption: " + catalogItem.getName());

        // Publish redemption event
        redemptionEventProducer.publishRedemptionEvent(savedRedemption);

        log.info("Redemption created with ID: {}", redemptionId);
        return mapToResponse(savedRedemption);
    }

    public RedemptionResponse getRedemption(String redemptionId) {
        log.debug("Fetching redemption with ID: {}", redemptionId);
        Redemption redemption = redemptionRepository.findByRedemptionId(redemptionId)
                .orElseThrow(() -> new RuntimeException("Redemption not found with ID: " + redemptionId));
        return mapToResponse(redemption);
    }

    public List<RedemptionResponse> getCustomerRedemptions(String customerId) {
        log.debug("Fetching redemptions for customer: {}", customerId);
        return redemptionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<RedemptionCatalog> getCatalog() {
        log.debug("Fetching redemption catalog");
        return catalogRepository.findByAvailable(true);
    }

    public List<RedemptionCatalog> getCatalogByCategory(String category) {
        log.debug("Fetching redemption catalog by category: {}", category);
        return catalogRepository.findByCategory(category);
    }

    @Transactional
    public RedemptionResponse updateRedemptionStatus(String redemptionId, RedemptionStatus newStatus, String details) {
        log.info("Updating redemption {} status to {}", redemptionId, newStatus);

        Redemption redemption = redemptionRepository.findByRedemptionId(redemptionId)
                .orElseThrow(() -> new RuntimeException("Redemption not found with ID: " + redemptionId));

        redemption.setStatus(newStatus);

        if (newStatus == RedemptionStatus.FULFILLED) {
            redemption.setFulfilledAt(LocalDateTime.now());
            redemption.setFulfillmentDetails(details);
        } else if (newStatus == RedemptionStatus.REJECTED) {
            redemption.setRejectionReason(details);
        }

        Redemption updatedRedemption = redemptionRepository.save(redemption);
        log.info("Redemption status updated successfully");

        return mapToResponse(updatedRedemption);
    }

    private RedemptionResponse mapToResponse(Redemption redemption) {
        return RedemptionResponse.builder()
                .redemptionId(redemption.getRedemptionId())
                .customerId(redemption.getCustomerId())
                .catalogItemId(redemption.getCatalogItemId())
                .itemName(redemption.getItemName())
                .pointsRedeemed(redemption.getPointsRedeemed())
                .status(redemption.getStatus())
                .rejectionReason(redemption.getRejectionReason())
                .fulfillmentDetails(redemption.getFulfillmentDetails())
                .createdAt(redemption.getCreatedAt())
                .updatedAt(redemption.getUpdatedAt())
                .fulfilledAt(redemption.getFulfilledAt())
                .build();
    }
}
