
package com.ravindra.upi.payment.controller;

import com.ravindra.upi.payment.dto.PaymentRequestDto;
import com.ravindra.upi.payment.dto.PaymentResponseDto;
import com.ravindra.upi.payment.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDto> createPayment(
            @Valid @RequestBody PaymentRequestDto requestDto) {

        PaymentResponseDto response =
                paymentService.createPayment(requestDto);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }
}