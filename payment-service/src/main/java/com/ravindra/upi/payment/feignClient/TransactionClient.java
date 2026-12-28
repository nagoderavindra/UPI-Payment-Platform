
package com.ravindra.upi.payment.feignClient;

import com.ravindra.upi.payment.dto.TransactionRequestDto;
import com.ravindra.upi.payment.dto.TransactionResponseDto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "transaction-service")
public interface TransactionClient {

    // Create Transaction
    @PostMapping("/api/transactions")
    TransactionResponseDto createTransaction(
            @RequestBody TransactionRequestDto requestDto
    );

    // Update Transaction Status
    @PutMapping("/api/transactions/{transactionId}/status")
    TransactionResponseDto updateTransactionStatus(
            @PathVariable("transactionId") String transactionId,
            @RequestParam("status") String status
    );
}
