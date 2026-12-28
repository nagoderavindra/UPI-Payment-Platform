package com.ravindra.upi.customer_service.service;

import com.ravindra.upi.customer_service.dto.CustomerRequestDto;
import com.ravindra.upi.customer_service.dto.CustomerResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;


public interface  CustomerService {

     CustomerResponseDto createcustomer(CustomerRequestDto customerRequestDto);

    CustomerResponseDto getCustomerById(Long id);

       CustomerResponseDto  updateCustomer(Long id , CustomerRequestDto customerRequestDto);

    void deleteCustomer(Long id);

    List<CustomerResponseDto> getAllCustomer();

             Page<CustomerResponseDto> getAllCustomer(Pageable pageable);


}
