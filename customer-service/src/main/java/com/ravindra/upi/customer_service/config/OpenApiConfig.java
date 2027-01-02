package com.ravindra.upi.customer_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {


       @Bean
      public OpenAPI customerserviceOpenApi()
      {
       return new OpenAPI()
               .info(new Info()

                       .title("UPI Payment Platform  Cistomer service")
                       .description("customer Management System")
                       .version("1.0.0")
               );
      }
}
