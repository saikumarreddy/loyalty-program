package com.loyalty.platform.repository;

import com.loyalty.platform.domain.redemption.RedemptionCatalog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RedemptionCatalogRepository extends MongoRepository<RedemptionCatalog, String> {

    Optional<RedemptionCatalog> findByCatalogItemId(String catalogItemId);

    List<RedemptionCatalog> findByAvailable(Boolean available);

    List<RedemptionCatalog> findByCategory(String category);

    List<RedemptionCatalog> findByPointsCostLessThanEqual(Double maxPoints);
}
