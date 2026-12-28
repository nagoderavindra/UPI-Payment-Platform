package com.ravindra.upi.customer_service.controller;

import com.ravindra.upi.customer_service.dto.CustomerRequestDto;
import com.ravindra.upi.customer_service.dto.CustomerResponseDto;

import com.ravindra.upi.customer_service.service.CustomerService;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping ("/api/customer")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }


    @PostMapping("/create")
    public ResponseEntity<CustomerResponseDto> createcustomer(
            @Valid @RequestBody CustomerRequestDto requestDto) {
        CustomerResponseDto responseDto = customerService.createcustomer(requestDto);

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }


    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDto> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(
                customerService.getCustomerById(id)
        );
    }

    @GetMapping
    public ResponseEntity<Page<CustomerResponseDto>> getAllCustomer(

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction)
    {

              Sort.Direction sortdirection= Sort.Direction.fromString(direction);
         Pageable pageable =
                 PageRequest.of(page ,size,Sort.by(sortdirection,sortBy));

            return ResponseEntity.ok(customerService.getAllCustomer(pageable));
        }

        @PutMapping("/{id}")
        public ResponseEntity<CustomerResponseDto> updateCustomer(
                @PathVariable Long id,
                @Valid @RequestBody CustomerRequestDto requestDto)
        {
                      CustomerResponseDto response =  customerService.updateCustomer(id, requestDto);

                      return ResponseEntity.ok(response);

        }

        @DeleteMapping("/{id}")
        public ResponseEntity<String> deletecustomer(@PathVariable Long id)
        {
            customerService.deleteCustomer(id);

              return ResponseEntity.ok("customer delete successfully");
        }

}
