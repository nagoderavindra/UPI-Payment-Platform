
package com.ravindra.upi.payment.feignClient;

import com.ravindra.upi.payment.dto.AccountResponseDto;
import com.ravindra.upi.payment.dto.TransferRequestDto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "account-service")
public interface AccountClient {

    // Fetch Account By ID
    @GetMapping("/api/account/{id}")
    AccountResponseDto getAccountById(
            @PathVariable("id") Long id
    );

    // Fetch Account By Account Number
    @GetMapping("/api/account/by-number/{accountNumber}")
    AccountResponseDto getAccountByAccountNumber(
            @PathVariable("accountNumber") String accountNumber
    );

    // Transfer Amount
    @PostMapping("/api/account/transfer")
    String transferAmount(
            @RequestBody TransferRequestDto request
    );
}
