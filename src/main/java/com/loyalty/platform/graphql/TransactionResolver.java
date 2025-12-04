package com.loyalty.platform.graphql;

import com.loyalty.platform.dto.TransactionRequest;
import com.loyalty.platform.dto.TransactionResponse;
import com.loyalty.platform.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class TransactionResolver {

    private final TransactionService transactionService;

    @QueryMapping
    public TransactionResponse transaction(@Argument String transactionId) {
        return transactionService.getTransaction(transactionId);
    }

    @QueryMapping
    public List<TransactionResponse> customerTransactions(@Argument String customerId) {
        return transactionService.getCustomerTransactions(customerId);
    }

    @MutationMapping
    public TransactionResponse createTransaction(@Argument TransactionRequest input) {
        return transactionService.createTransaction(input);
    }
}
