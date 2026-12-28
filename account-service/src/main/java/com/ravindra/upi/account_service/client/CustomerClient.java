
package com.ravindra.upi.account_service.client;

import com.ravindra.upi.account_service.dto.CustomerResponseDto;
import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(name = "customer-service")
public interface CustomerClient {

      @GetMapping("/api/customer/{id}")
     CustomerResponseDto getCustomerById(@PathVariable("id") long customerid);

}
