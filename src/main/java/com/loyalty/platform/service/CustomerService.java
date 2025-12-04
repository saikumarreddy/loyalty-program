package com.loyalty.platform.service;

import com.loyalty.platform.domain.customer.Customer;
import com.loyalty.platform.domain.customer.CustomerStatus;
import com.loyalty.platform.domain.customer.CustomerTier;
import com.loyalty.platform.dto.CustomerRegistrationRequest;
import com.loyalty.platform.dto.CustomerResponse;
import com.loyalty.platform.exception.CustomerNotFoundException;
import com.loyalty.platform.exception.DuplicateCustomerException;
import com.loyalty.platform.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse registerCustomer(CustomerRegistrationRequest request) {
        log.info("Registering new customer with email: {}", request.getEmail());

        // Check for duplicate email
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateCustomerException("Customer with email " + request.getEmail() + " already exists");
        }

        // Generate unique customer ID
        String customerId = "CUST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Create customer entity
        Customer customer = Customer.builder()
                .customerId(customerId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .tier(request.getTier() != null ? request.getTier() : CustomerTier.BRONZE)
                .status(CustomerStatus.ACTIVE)
                .totalPointsEarned(0.0)
                .totalPointsRedeemed(0.0)
                .build();

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer registered successfully with ID: {}", savedCustomer.getCustomerId());

        return mapToResponse(savedCustomer);
    }

    public CustomerResponse getCustomer(String customerId) {
        log.debug("Fetching customer with ID: {}", customerId);
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
        return mapToResponse(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        log.debug("Fetching all customers");
        return customerRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<CustomerResponse> getCustomersByTier(CustomerTier tier) {
        log.debug("Fetching customers by tier: {}", tier);
        return customerRepository.findByTier(tier).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerResponse updateCustomerTier(String customerId, CustomerTier newTier) {
        log.info("Updating tier for customer: {} to {}", customerId, newTier);
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));

        customer.setTier(newTier);
        Customer updatedCustomer = customerRepository.save(customer);
        log.info("Customer tier updated successfully");

        return mapToResponse(updatedCustomer);
    }

    @Transactional
    public CustomerResponse updateCustomerStatus(String customerId, CustomerStatus newStatus) {
        log.info("Updating status for customer: {} to {}", customerId, newStatus);
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));

        customer.setStatus(newStatus);
        Customer updatedCustomer = customerRepository.save(customer);
        log.info("Customer status updated successfully");

        return mapToResponse(updatedCustomer);
    }

    @Transactional
    public void updatePointsEarned(String customerId, Double points) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));

        customer.setTotalPointsEarned(customer.getTotalPointsEarned() + points);
        customerRepository.save(customer);
        log.debug("Updated points earned for customer: {}", customerId);
    }

    @Transactional
    public void updatePointsRedeemed(String customerId, Double points) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));

        customer.setTotalPointsRedeemed(customer.getTotalPointsRedeemed() + points);
        customerRepository.save(customer);
        log.debug("Updated points redeemed for customer: {}", customerId);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        /*return CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .tier(customer.getTier())
                .status(customer.getStatus())
                .totalPointsEarned(customer.getTotalPointsEarned())
                .totalPointsRedeemed(customer.getTotalPointsRedeemed())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();*/

                BeanUtils.copyProperties(customer,response);
                return response;
    }
}
