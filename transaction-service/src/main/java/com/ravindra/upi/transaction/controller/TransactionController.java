
package com.ravindra.upi.transaction.controller;

import com.ravindra.upi.transaction.dto.TransactionRequestDto;
import com.ravindra.upi.transaction.dto.TransactionResponseDto;
import com.ravindra.upi.transaction.service.TransactionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Create Transaction
    @PostMapping
    public ResponseEntity<TransactionResponseDto> createTransaction(
            @RequestBody TransactionRequestDto requestDto) {

        TransactionResponseDto responseDto =
                transactionService.createTransaction(requestDto);

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    // Update Transaction Status
    @PutMapping("/{transactionId}/status")
    public ResponseEntity<TransactionResponseDto> updateTransactionStatus(
            @PathVariable String transactionId,
            @RequestParam String status) {

        TransactionResponseDto response =
                transactionService.updateTransactionStatus(
                        transactionId,
                        status
                );

        return ResponseEntity.ok(response);
    }
}
