
package com.ravindra.upi.transaction.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravindra.upi.transaction.dto.AccountResponseDto;
import com.ravindra.upi.transaction.dto.TransactionRequestDto;
import com.ravindra.upi.transaction.dto.TransactionResponseDto;
import com.ravindra.upi.transaction.entity.Transaction;
import com.ravindra.upi.transaction.entity.TransactionStatus;
import com.ravindra.upi.transaction.event.TransactionCreatedEvent;
import com.ravindra.upi.transaction.event.TransactionEventProducer;
import com.ravindra.upi.transaction.feignClient.AccountClient;
import com.ravindra.upi.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final ObjectMapper objectMapper;
    private final AccountClient accountClient;
    private final TransactionEventProducer eventProducer;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            ObjectMapper objectMapper,
            AccountClient accountClient,
            TransactionEventProducer eventProducer) {

        this.transactionRepository = transactionRepository;
        this.objectMapper = objectMapper;
        this.accountClient = accountClient;
        this.eventProducer = eventProducer;
    }

    @Override
    public TransactionResponseDto createTransaction(
            TransactionRequestDto requestDto) {

        // 1. Validate Sender and Receiver IDs
        if (requestDto.getSenderAccountId()
                .equals(requestDto.getReceiverAccountId())) {

            throw new IllegalArgumentException(
                    "Sender and receiver account cannot be same");
        }

        // 2. Get Sender Account Details
        AccountResponseDto senderAccount =
                accountClient.getaccountById(
                        requestDto.getSenderAccountId());

        // 3. Get Receiver Account Details
        AccountResponseDto receiverAccount =
                accountClient.getaccountById(
                        requestDto.getReceiverAccountId());

        // 4. Validate Sender Status
        if (!"ACTIVE".equalsIgnoreCase(senderAccount.getStatus())) {
            throw new IllegalArgumentException(
                    "Sender account is not active");
        }

        // 5. Validate Receiver Status
        if (!"ACTIVE".equalsIgnoreCase(receiverAccount.getStatus())) {
            throw new IllegalArgumentException(
                    "Receiver account is not active");
        }

        // 6. Validate Sufficient Balance
        if (senderAccount.getBalance()
                .compareTo(requestDto.getAmount()) < 0) {

            throw new IllegalArgumentException(
                    "Insufficient account balance");
        }

        // 7. DTO to Entity Mapping
        Transaction transaction =
                objectMapper.convertValue(
                        requestDto, Transaction.class);

        transaction.setStatus(TransactionStatus.PENDING);

        // 8. Save Transaction
        Transaction savedTransaction =
                transactionRepository.save(transaction);

        // 9. Create Transaction Event
        TransactionCreatedEvent event =
                new TransactionCreatedEvent(
                        savedTransaction.getTransactionId(),
                        savedTransaction.getSenderAccountId(),
                        savedTransaction.getReceiverAccountId(),
                        savedTransaction.getAmount(),
                        savedTransaction.getTransactionType(),
                        savedTransaction.getCreatedAt()
                );

        // 10. Publish Event to Kafka
        eventProducer.publishTransactionCreatedEvent(event);

        // 11. Convert Entity to Response DTO
        return objectMapper.convertValue(
                savedTransaction,
                TransactionResponseDto.class);
    }

    // Update Transaction Status
    @Override
    @Transactional
    public TransactionResponseDto updateTransactionStatus(
            String transactionId, String status) {

        // 1. Find Transaction
        Transaction transaction =
                transactionRepository.findByTransactionId(transactionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Transaction not found: " + transactionId));

        // 2. Validate Status Input
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Transaction status cannot be empty");
        }

        TransactionStatus newStatus;

        try {
            newStatus = TransactionStatus.valueOf(
                    status.trim().toUpperCase(Locale.ROOT));

        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid transaction status: " + status);
        }

        // 3. Allow only SUCCESS or FAILED
        if (newStatus != TransactionStatus.SUCCESS
                && newStatus != TransactionStatus.FAILED) {

            throw new IllegalArgumentException(
                    "Transaction can only be updated to SUCCESS or FAILED");
        }

        // 4. Check Current Transaction Status
        if (transaction.getStatus() != TransactionStatus.PENDING) {

            throw new IllegalStateException(
                    "Transaction status cannot be changed. Current status: "
                            + transaction.getStatus());
        }

        // 5. Update Status
        transaction.setStatus(newStatus);

        // 6. Save Updated Transaction
        Transaction updatedTransaction =
                transactionRepository.save(transaction);

        // 7. Return Response
        return objectMapper.convertValue(
                updatedTransaction,
                TransactionResponseDto.class);
    }
}
