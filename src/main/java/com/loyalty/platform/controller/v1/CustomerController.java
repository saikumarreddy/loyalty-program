package com.loyalty.platform.controller.v1;

import com.loyalty.platform.domain.customer.CustomerStatus;
import com.loyalty.platform.domain.customer.CustomerTier;
import com.loyalty.platform.dto.CustomerRegistrationRequest;
import com.loyalty.platform.dto.CustomerResponse;
import com.loyalty.platform.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "APIs for managing customer profiles and tiers")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @Operation(summary = "Register a new customer", description = "Creates a new customer account with default BRONZE tier")
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CustomerRegistrationRequest request) {
        CustomerResponse response = customerService.registerCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer by ID", description = "Retrieves customer profile information")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable String customerId) {
        CustomerResponse response = customerService.getCustomer(customerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieves all registered customers")
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/tier/{tier}")
    @Operation(summary = "Get customers by tier", description = "Retrieves all customers in a specific tier")
    public ResponseEntity<List<CustomerResponse>> getCustomersByTier(@PathVariable CustomerTier tier) {
        List<CustomerResponse> customers = customerService.getCustomersByTier(tier);
        return ResponseEntity.ok(customers);
    }

    @PutMapping("/{customerId}/tier")
    @Operation(summary = "Update customer tier", description = "Updates the tier level for a customer")
    public ResponseEntity<CustomerResponse> updateCustomerTier(
            @PathVariable String customerId,
            @RequestParam CustomerTier tier) {
        CustomerResponse response = customerService.updateCustomerTier(customerId, tier);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{customerId}/status")
    @Operation(summary = "Update customer status", description = "Updates the status of a customer account")
    public ResponseEntity<CustomerResponse> updateCustomerStatus(
            @PathVariable String customerId,
            @RequestParam CustomerStatus status) {
        CustomerResponse response = customerService.updateCustomerStatus(customerId, status);
        return ResponseEntity.ok(response);
    }
}
