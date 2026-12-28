package com.ravindra.upi.account_service.service;

import com.ravindra.upi.account_service.client.CustomerClient;
import com.ravindra.upi.account_service.dto.CustomerResponseDto;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceGateway {

    private final CustomerClient customerClient;

    public CustomerServiceGateway(CustomerClient customerClient) {
        this.customerClient = customerClient;
    }

    @CircuitBreaker(
            name = "customerService",
            fallbackMethod = "customerServiceFallback"
    )
    public CustomerResponseDto getCustomerById(Long customerId) {

        return customerClient.getCustomerById(customerId);
    }

    public CustomerResponseDto customerServiceFallback(
            Long customerId,
            Throwable exception) {

        throw new RuntimeException(
                "Customer Service is currently unavailable. Please try again later."
        );
    }
}