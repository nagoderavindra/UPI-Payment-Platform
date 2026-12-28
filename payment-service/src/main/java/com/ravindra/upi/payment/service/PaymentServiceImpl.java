
package com.ravindra.upi.payment.service;

import com.ravindra.upi.payment.dto.PaymentRequestDto;
import com.ravindra.upi.payment.dto.PaymentResponseDto;
import com.ravindra.upi.payment.dto.TransactionRequestDto;
import com.ravindra.upi.payment.dto.TransactionResponseDto;
import com.ravindra.upi.payment.dto.AccountResponseDto;
import com.ravindra.upi.payment.dto.TransferRequestDto;

import com.ravindra.upi.payment.entity.Payment;
import com.ravindra.upi.payment.entity.PaymentMethod;
import com.ravindra.upi.payment.entity.PaymentStatus;

import com.ravindra.upi.payment.event.TransactionCreatedEvent;

import com.ravindra.upi.payment.feignClient.AccountClient;
import com.ravindra.upi.payment.feignClient.TransactionClient;

import com.ravindra.upi.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final TransactionClient transactionClient;
    private final AccountClient accountClient;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            TransactionClient transactionClient,
            AccountClient accountClient) {

        this.paymentRepository = paymentRepository;
        this.transactionClient = transactionClient;
        this.accountClient = accountClient;
    }

    // ==========================================
    // 1. Existing Synchronous Payment Processing
    // ==========================================

    @Override
    public PaymentResponseDto createPayment(
            PaymentRequestDto requestDto) {

        if (requestDto.getAmount() == null ||
                requestDto.getAmount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero");
        }

        AccountResponseDto senderAccount =
                accountClient.getAccountByAccountNumber(
                        requestDto.getSenderAccountNumber());

        AccountResponseDto receiverAccount =
                accountClient.getAccountByAccountNumber(
                        requestDto.getReceiverAccountNumber());

        if (senderAccount == null || receiverAccount == null) {
            throw new IllegalStateException(
                    "Sender or Receiver account not found");
        }

        if (senderAccount.getId().equals(receiverAccount.getId())) {
            throw new IllegalArgumentException(
                    "Sender and Receiver accounts cannot be same");
        }

        if (!"ACTIVE".equalsIgnoreCase(
                String.valueOf(senderAccount.getStatus())) ||
                !"ACTIVE".equalsIgnoreCase(
                        String.valueOf(receiverAccount.getStatus()))) {

            throw new IllegalStateException(
                    "Sender or Receiver account is inactive");
        }

        String transactionId = "TXN-" + UUID.randomUUID();

        TransactionRequestDto transactionRequest =
                new TransactionRequestDto();

        transactionRequest.setTransactionId(transactionId);
        transactionRequest.setSenderAccountId(senderAccount.getId());
        transactionRequest.setReceiverAccountId(receiverAccount.getId());
        transactionRequest.setAmount(requestDto.getAmount());
        transactionRequest.setTransactionType(
                requestDto.getPaymentMethod().name());

        transactionRequest.setRemarks(
                "Payment through " +
                        requestDto.getPaymentMethod().name());

        TransactionResponseDto transactionResponse =
                transactionClient.createTransaction(transactionRequest);

        if (transactionResponse == null ||
                transactionResponse.getTransactionId() == null ||
                transactionResponse.getTransactionId().trim().isEmpty()) {

            throw new RuntimeException(
                    "Transaction creation failed");
        }

        if (transactionResponse.getStatus() == null ||
                !"PENDING".equalsIgnoreCase(
                        transactionResponse.getStatus())) {

            throw new IllegalStateException(
                    "Transaction is not in PENDING status");
        }

        Payment payment = new Payment();

        payment.setPaymentReference("PAY-" + UUID.randomUUID());
        payment.setTransactionId(
                transactionResponse.getTransactionId());
        payment.setSenderAccountId(
                transactionResponse.getSenderAccountId());
        payment.setReceiverAccountId(
                transactionResponse.getReceiverAccountId());
        payment.setAmount(transactionResponse.getAmount());
        payment.setPaymentMethod(requestDto.getPaymentMethod());
        payment.setStatus(PaymentStatus.INITIATED);

        payment = paymentRepository.save(payment);

        TransferRequestDto transferRequest =
                new TransferRequestDto();

        transferRequest.setSenderAccountNumber(
                requestDto.getSenderAccountNumber());

        transferRequest.setReceiverAccountNumber(
                requestDto.getReceiverAccountNumber());

        transferRequest.setAmount(requestDto.getAmount());

        try {

            accountClient.transferAmount(transferRequest);

        } catch (RuntimeException transferException) {

            payment.setStatus(PaymentStatus.FAILED);

            Payment failedPayment =
                    paymentRepository.save(payment);

            try {
                transactionClient.updateTransactionStatus(
                        transactionResponse.getTransactionId(),
                        "FAILED");
            } catch (RuntimeException statusException) {
                transferException.addSuppressed(statusException);
            }

            return buildPaymentResponse(failedPayment);
        }

        payment.setStatus(PaymentStatus.SUCCESS);

        Payment successfulPayment =
                paymentRepository.save(payment);

        try {
            transactionClient.updateTransactionStatus(
                    transactionResponse.getTransactionId(),
                    "SUCCESS");
        } catch (RuntimeException statusException) {
            // Transfer is already successful.
            // Do not mark Payment as FAILED.
            System.err.println(
                    "Transaction status update failed: " +
                            statusException.getMessage());
        }

        return buildPaymentResponse(successfulPayment);
    }

    // ==========================================
    // 2. Kafka Event Payment Processing
    // ==========================================

    @Override
    public void processTransactionEvent(
            TransactionCreatedEvent event) {

        // Step 1: Validate Event
        if (event == null ||
                event.getTransactionId() == null ||
                event.getTransactionId().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid transaction event");
        }

        // Step 2: Idempotency Check
        if (paymentRepository.existsByTransactionId(
                event.getTransactionId())) {

            System.out.println(
                    "Duplicate event ignored: " +
                            event.getTransactionId());

            return;
        }

        // Step 3: Validate Amount
        if (event.getAmount() == null ||
                event.getAmount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid payment amount");
        }

        // Step 4: Convert Payment Method
        PaymentMethod paymentMethod;

        try {
            paymentMethod = PaymentMethod.valueOf(
                    event.getTransactionType().toUpperCase());

        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(
                    "Invalid payment method: " +
                            event.getTransactionType(), ex);
        }

        // Step 5: Create Payment
        Payment payment = new Payment();

        payment.setPaymentReference(
                "PAY-" + UUID.randomUUID());

        payment.setTransactionId(event.getTransactionId());

        payment.setSenderAccountId(event.getSenderAccountId());

        payment.setReceiverAccountId(event.getReceiverAccountId());

        payment.setAmount(event.getAmount());

        payment.setPaymentMethod(paymentMethod);

        payment.setStatus(PaymentStatus.INITIATED);

        payment = paymentRepository.save(payment);

        // Step 6: Fetch and Validate Accounts
        try {

            AccountResponseDto senderAccount =
                    accountClient.getAccountById(
                            event.getSenderAccountId());

            AccountResponseDto receiverAccount =
                    accountClient.getAccountById(
                            event.getReceiverAccountId());

            if (senderAccount == null || receiverAccount == null) {
                throw new IllegalStateException(
                        "Sender or Receiver account not found");
            }

            if (senderAccount.getId().equals(receiverAccount.getId())) {
                throw new IllegalArgumentException(
                        "Sender and Receiver cannot be same");
            }

            if (!"ACTIVE".equalsIgnoreCase(
                    senderAccount.getStatus()) ||
                    !"ACTIVE".equalsIgnoreCase(
                            receiverAccount.getStatus())) {

                throw new IllegalStateException(
                        "Sender or Receiver account is inactive");
            }

            // Step 7: Prepare Transfer Request
            TransferRequestDto transferRequest =
                    new TransferRequestDto();

            transferRequest.setSenderAccountNumber(
                    senderAccount.getAccountNumber());

            transferRequest.setReceiverAccountNumber(
                    receiverAccount.getAccountNumber());

            transferRequest.setAmount(event.getAmount());

            // Step 8: Actual Money Transfer
            accountClient.transferAmount(transferRequest);

        } catch (RuntimeException transferException) {

            // Step 9: Payment Failed
            payment.setStatus(PaymentStatus.FAILED);

            paymentRepository.save(payment);

            try {
                transactionClient.updateTransactionStatus(
                        event.getTransactionId(),
                        "FAILED");
            } catch (RuntimeException statusException) {
                transferException.addSuppressed(statusException);
            }

            throw transferException;
        }

        // Step 10: Payment Successful
        payment.setStatus(PaymentStatus.SUCCESS);

        paymentRepository.save(payment);

        // Step 11: Update Transaction Status
        try {
            transactionClient.updateTransactionStatus(
                    event.getTransactionId(),
                    "SUCCESS");

        } catch (RuntimeException statusException) {

            // Money transfer succeeded.
            // Keep Payment status SUCCESS.
            System.err.println(
                    "Transaction status update failed: " +
                            statusException.getMessage());
        }

        System.out.println(
                "Payment completed successfully: " +
                        event.getTransactionId());
    }

    // ==========================================
    // 3. Payment Response Builder
    // ==========================================

    private PaymentResponseDto buildPaymentResponse(
            Payment payment) {

        PaymentResponseDto responseDto =
                new PaymentResponseDto();

        responseDto.setId(payment.getId());

        responseDto.setPaymentReference(
                payment.getPaymentReference());

        responseDto.setTransactionId(
                payment.getTransactionId());

        responseDto.setSenderAccountId(
                payment.getSenderAccountId());

        responseDto.setReceiverAccountId(
                payment.getReceiverAccountId());

        responseDto.setAmount(payment.getAmount());

        responseDto.setPaymentMethod(
                payment.getPaymentMethod());

        responseDto.setStatus(payment.getStatus());

        responseDto.setCreatedAt(payment.getCreatedAt());

        return responseDto;
    }
}
