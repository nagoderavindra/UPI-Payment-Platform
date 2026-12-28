package com.ravindra.upi.payment.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionCreatedEvent {

    private String transactionId;
    private Long senderAccountId;
    private Long receiverAccountId;
    private BigDecimal amount;
    private String transactionType;
    private LocalDateTime createdAt;

    public TransactionCreatedEvent() {
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Long getSenderAccountId() {
        return senderAccountId;
    }

    public Long getReceiverAccountId() {
        return receiverAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
