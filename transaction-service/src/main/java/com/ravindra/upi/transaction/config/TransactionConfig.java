package com.ravindra.upi.transaction.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionConfig {


           public ObjectMapper objectMapper()
           {
               return  new ObjectMapper();
           }

}
