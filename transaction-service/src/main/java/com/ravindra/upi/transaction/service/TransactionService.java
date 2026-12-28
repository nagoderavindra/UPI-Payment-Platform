package com.ravindra.upi.transaction.service;

import com.ravindra.upi.transaction.dto.TransactionRequestDto;
import com.ravindra.upi.transaction.dto.TransactionResponseDto;

public interface TransactionService {

             TransactionResponseDto createTransaction(TransactionRequestDto requestDto);

    TransactionResponseDto updateTransactionStatus(
            String transactionId,
            String status
    );
}
