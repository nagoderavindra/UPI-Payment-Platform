package com.ravindra.upi.customer_service.service;

import com.ravindra.upi.customer_service.dto.CustomerRequestDto;
import com.ravindra.upi.customer_service.dto.CustomerResponseDto;
import com.ravindra.upi.customer_service.entity.Customer;
import com.ravindra.upi.customer_service.exception.CustomerNotFoundException;
import com.ravindra.upi.customer_service.exception.DuplicateEmailException;
import com.ravindra.upi.customer_service.repository.CustomerRepository;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class CustomerServiceImpl implements CustomerService {

     private final CustomerRepository customerRepository;

      private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }


    @Override
    public CustomerResponseDto createcustomer(CustomerRequestDto requestDto) {


        if(customerRepository.existsByEmail(requestDto.getEmail()))
        {
            throw  new DuplicateEmailException
                    ("Email alredy exists"+requestDto.getEmail());
        }

           Customer customer = new Customer();

           customer.setFullName(requestDto.getFullName());
           customer.setEmail(requestDto.getEmail());
        customer.setMobileNumber(requestDto.getMobileNumber());
        Customer savedCustomer =   customerRepository.save(customer);
        log.info("customer create successfully "+ savedCustomer.getId());

        return  mapToResponseDto(savedCustomer); 
    }

    @Override
    public CustomerResponseDto getCustomerById(Long id) {
        log.info("feching customer customer id: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> {

                    log.warn("customer not found id :{}" + id);

                    return new CustomerNotFoundException("customer not found with id" + id);
                });
        log.info("customer feach successfully  customer id:{}"+id);
        
        return mapToResponseDto(customer);
    }

    @Override
    public CustomerResponseDto updateCustomer(
            Long id, CustomerRequestDto requestDto) {


        Customer  customer =  customerRepository.findById(id)
                        .orElseThrow(()-> new CustomerNotFoundException
                                ("Customer not found with id"+id));

               if(!customer.getEmail().equals(requestDto.getEmail())
                   &&  customerRepository.existsByEmail(requestDto.getEmail()))
               {
                    log.warn("customer creation field email already exist");
                   throw new DuplicateEmailException(
                           " Email already exist"+requestDto.getEmail());
               }
               customer.setFullName(requestDto.getFullName());
               customer.setEmail(requestDto.getEmail());
               customer.setMobileNumber(requestDto.getMobileNumber());

               Customer saveCustomer =   customerRepository.save(customer);

               return mapToResponseDto(saveCustomer);
    }

    @Override
    public void deleteCustomer(Long id) {

              Customer  customer = customerRepository.findById(id)
                      .orElseThrow(()->new CustomerNotFoundException("customer not found id"+id));
              customerRepository.delete(customer);

    }

    @Override
    public List<CustomerResponseDto> getAllCustomer() {
        return customerRepository.findAll()
                .stream().map(this::mapToResponseDto)
                .collect(Collectors.toList());


    }

    @Override
    public Page<CustomerResponseDto> getAllCustomer(Pageable pageable) {

    return customerRepository.findAll(pageable)
                .map(this::mapToResponseDto);
    }


    private CustomerResponseDto mapToResponseDto(Customer savedCustomer) {

        CustomerResponseDto responseDto = new CustomerResponseDto();
        responseDto.setId(savedCustomer.getId());
        responseDto.setFullName(savedCustomer.getFullName());
        responseDto.setEmail(savedCustomer.getEmail());
        responseDto.setMobileNumber(savedCustomer.getMobileNumber());
        responseDto.setStatus(savedCustomer.getStatus().name());
        responseDto.setCreatedAt(savedCustomer.getCreatedAt());
        return responseDto;

    }
}
