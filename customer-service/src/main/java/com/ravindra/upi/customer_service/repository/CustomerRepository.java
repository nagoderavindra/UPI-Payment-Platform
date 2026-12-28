package com.ravindra.upi.customer_service.repository;

import com.ravindra.upi.customer_service.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository  extends JpaRepository <Customer,Long>{

    //boolean existsByEmail(String email);

    boolean existsByEmail(String email);


}
