package com.loyalty.platform.graphql;

import com.loyalty.platform.domain.customer.CustomerTier;
import com.loyalty.platform.dto.CustomerRegistrationRequest;
import com.loyalty.platform.dto.CustomerResponse;
import com.loyalty.platform.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CustomerResolver {

    private final CustomerService customerService;

    @QueryMapping
    public CustomerResponse customer(@Argument String customerId) {
        return customerService.getCustomer(customerId);
    }

    @QueryMapping
    public List<CustomerResponse> allCustomers() {
        return customerService.getAllCustomers();
    }

    @QueryMapping
    public List<CustomerResponse> customersByTier(@Argument CustomerTier tier) {
        return customerService.getCustomersByTier(tier);
    }

    @MutationMapping
    public CustomerResponse registerCustomer(@Argument CustomerRegistrationRequest input) {
        return customerService.registerCustomer(input);
    }

    @MutationMapping
    public CustomerResponse updateCustomerTier(@Argument String customerId, @Argument CustomerTier tier) {
        return customerService.updateCustomerTier(customerId, tier);
    }
}
