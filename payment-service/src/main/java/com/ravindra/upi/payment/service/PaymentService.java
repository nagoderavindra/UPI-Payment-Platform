package com.ravindra.upi.payment.service;

import com.ravindra.upi.payment.dto.PaymentRequestDto;
import com.ravindra.upi.payment.dto.PaymentResponseDto;
import com.ravindra.upi.payment.event.TransactionCreatedEvent;

public interface PaymentService {

    PaymentResponseDto createPayment(PaymentRequestDto requestDto);
    void processTransactionEvent(TransactionCreatedEvent event);
}
