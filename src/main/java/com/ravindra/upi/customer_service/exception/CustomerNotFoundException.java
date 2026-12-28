package com.ravindra.upi.customer_service.exception;

public class CustomerNotFoundException  extends RuntimeException{
    public CustomerNotFoundException(String message)
    {
        super(message);
    }
}
