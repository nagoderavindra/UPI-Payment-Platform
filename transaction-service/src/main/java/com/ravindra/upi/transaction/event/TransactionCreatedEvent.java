
package com.ravindra.upi.transaction.event;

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

    public TransactionCreatedEvent(
            String transactionId,
            Long senderAccountId,
            Long receiverAccountId,
            BigDecimal amount,
            String transactionType,
            LocalDateTime createdAt) {

        this.transactionId = transactionId;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.createdAt = createdAt;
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
