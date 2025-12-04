package com.loyalty.platform.repository;

import com.loyalty.platform.domain.customer.Customer;
import com.loyalty.platform.domain.customer.CustomerStatus;
import com.loyalty.platform.domain.customer.CustomerTier;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends MongoRepository<Customer, String> {

    Optional<Customer> findByCustomerId(String customerId);

    Optional<Customer> findByEmail(String email);

    List<Customer> findByTier(CustomerTier tier);

    List<Customer> findByStatus(CustomerStatus status);

    boolean existsByEmail(String email);

    boolean existsByCustomerId(String customerId);
}
