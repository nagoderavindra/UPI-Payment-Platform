
package com.ravindra.upi.customer_service.ServiceTest;

import com.ravindra.upi.customer_service.dto.CustomerRequestDto;
import com.ravindra.upi.customer_service.dto.CustomerResponseDto;
import com.ravindra.upi.customer_service.entity.Customer;
import com.ravindra.upi.customer_service.entity.CustomerStatus;
import com.ravindra.upi.customer_service.exception.CustomerNotFoundException;
import com.ravindra.upi.customer_service.exception.DuplicateEmailException;
import com.ravindra.upi.customer_service.repository.CustomerRepository;
import com.ravindra.upi.customer_service.service.CustomerServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;
   @InjectMocks
    private CustomerServiceImpl customerService;

       @Test
       void shouldThroExceptionEmailAlredyExist()
       {
           CustomerRequestDto requestDto = new CustomerRequestDto();

              requestDto.setFullName("Ravindra");
              requestDto.setEmail("test@gmail.com");
              requestDto.setMobileNumber("8600257780");

              when(customerRepository.existsByEmail("test@gmail.com"))
                      .thenReturn(true);
              assertThrows(
                      DuplicateEmailException.class,
                      () ->customerService.createcustomer(requestDto)
              );
           verify(customerRepository).existsByEmail("test@gmail.com");

           verify(customerRepository, never()).save(any(Customer.class));
       }

@Test
        void shouldCustomerReturnWhenIdExist()
        {
            Long customerId = 1L;

            Customer customer = new Customer();

            customer.setFullName("Ravindra");
            customer.setEmail("test@gmail.com");
            customer.setMobileNumber("8600224455");
            customer.setStatus(CustomerStatus.ACTIVE);
            customer.setId(customerId);


            when(customerRepository.findById(customerId))
                    .thenReturn(Optional.of(customer));

           CustomerResponseDto responseDto =  customerService.getCustomerById(customerId);

           assertNotNull(responseDto);
             assertEquals(customerId,responseDto.getId());
           assertEquals("Ravindra",responseDto.getFullName());
           assertEquals("test@gmail.com",responseDto.getEmail());
           assertEquals("8600224455",responseDto.getMobileNumber());
           assertEquals("ACTIVE",responseDto.getStatus());
            verify(customerRepository).findById(customerId);
        }



@Test
       void shouldThrowExceptionWhenCustomerNotFound()
       {
           Long customerId = 100L;
           when(customerRepository.findById(customerId))
                   .thenReturn(Optional.empty());

           assertThrows(
                   CustomerNotFoundException.class,
                   ()->customerService.getCustomerById(customerId)
           );
           verify(customerRepository).findById(customerId);
       }


}
