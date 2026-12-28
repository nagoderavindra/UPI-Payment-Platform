package com.ravindra.upi.account_service.exception;


import com.ravindra.upi.account_service.dto.ErrorResponse;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {


         @ExceptionHandler(AccountNotFoundException.class)
        public ResponseEntity<ErrorResponse>
         handleAccountNotFoundException(
                 AccountNotFoundException ex) {

             ErrorResponse response = new ErrorResponse(

                     LocalDateTime.now(),
                     HttpStatus.NOT_FOUND.value(),

                     ex.getMessage(),
                     "Not found"
             );


             return  new ResponseEntity<>(
                     response,
             HttpStatus.NOT_FOUND);


         }
         }


