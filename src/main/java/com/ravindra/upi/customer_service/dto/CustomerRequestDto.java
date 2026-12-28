package com.ravindra.upi.customer_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerRequestDto {


     @NotBlank(message = "full name is requierd")
     @Size(min = 2,max = 50)
     private String fullName;

     @NotBlank(message ="email is required")
     @Email(message = "please provide valid email ")
    private String email;

     @NotBlank(message = "mobail number is required")
     @Pattern(regexp = "^[0-9]{10}$",message = "mobail number must be exactly 10 number")
     private String mobileNumber;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
     this .mobileNumber = mobileNumber;
    }
}
