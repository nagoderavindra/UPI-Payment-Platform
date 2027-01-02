package com.ravindra.upi.customer_service.controller;

import com.ravindra.upi.customer_service.dto.CustomerRequestDto;
import com.ravindra.upi.customer_service.dto.CustomerResponseDto;

import com.ravindra.upi.customer_service.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

import org.hibernate.mapping.Value;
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


      @Operation(
               summary = "create customer",
               description = "create cusomer in Upi payment platform"
      )
     @ApiResponses(value = {
             @ApiResponse(responseCode = "201",
                description = "customer create successfully"),
                     @ApiResponse(responseCode = "400",

                     description = "Invalid cusomer request")

     })

    @PostMapping("/create")
    public ResponseEntity<CustomerResponseDto> createcustomer(
            @Valid @RequestBody CustomerRequestDto requestDto) {
        CustomerResponseDto responseDto = customerService.createcustomer(requestDto);

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }
    @Operation(
            summary = "Get the customer by id",
            description = "retrivel customer by id"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
            description = "retrive customer successfully"),
            @ApiResponse(responseCode = "400",
             description = "customer not found" )
    })
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDto> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(
                customerService.getCustomerById(id)
        );
    }

    @Operation(
            summary = "Get All Customers",
            description = "Retrieve all customers with pagination and sorting support"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customers retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<Page<CustomerResponseDto>> getAllCustomer(

            @Parameter(description = "Page number (starts from 0)")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of records per page")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Field used for sorting")
            @RequestParam(defaultValue = "fullName") String sortBy,

            @Parameter(description = "Sorting direction: asc or desc")
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortdirection = Sort.Direction.fromString(direction);

        Pageable pageable =
                PageRequest.of(page, size, Sort.by(sortdirection, sortBy));

        return ResponseEntity.ok(customerService.getAllCustomer(pageable));
    }
    @Operation(
            summary = "Update Customer",
            description = "Update an existing customer using customer ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid customer request"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
        @PutMapping("/{id}")
        public ResponseEntity<CustomerResponseDto> updateCustomer(
                @PathVariable Long id,
                @Valid @RequestBody CustomerRequestDto requestDto)
        {
                      CustomerResponseDto response =  customerService.updateCustomer(id, requestDto);

                      return ResponseEntity.ok(response);

        }
    @Operation(
            summary = "Delete Customer",
            description = "Delete an existing customer using customer ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
        @DeleteMapping("/{id}")
        public ResponseEntity<String> deletecustomer(@PathVariable Long id)
        {
            customerService.deleteCustomer(id);

              return ResponseEntity.ok("customer delete successfully");
        }

}
