package com.ravindra.upi.transaction.feignClient;


import com.ravindra.upi.transaction.dto.AccountResponseDto;
import com.ravindra.upi.transaction.dto.TransactionResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "account-service")
public interface AccountClient {


    @GetMapping("/api/account/{id}")
   public AccountResponseDto getaccountById(@PathVariable("id") Long accountId);

}
