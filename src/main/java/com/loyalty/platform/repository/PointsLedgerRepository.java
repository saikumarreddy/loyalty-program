package com.loyalty.platform.repository;

import com.loyalty.platform.domain.rewards.PointsLedger;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PointsLedgerRepository extends MongoRepository<PointsLedger, String> {

    Optional<PointsLedger> findByCustomerId(String customerId);

    boolean existsByCustomerId(String customerId);
}
