package com.loyalty.platform.repository;

import com.loyalty.platform.domain.redemption.Redemption;
import com.loyalty.platform.domain.redemption.RedemptionStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RedemptionRepository extends MongoRepository<Redemption, String> {

    Optional<Redemption> findByRedemptionId(String redemptionId);

    List<Redemption> findByCustomerId(String customerId);

    List<Redemption> findByCustomerIdOrderByCreatedAtDesc(String customerId);

    List<Redemption> findByStatus(RedemptionStatus status);

    List<Redemption> findByCustomerIdAndStatus(String customerId, RedemptionStatus status);
}
