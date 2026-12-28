package com.ravindra.upi.transaction.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionEventProducer {

    private static final String TOPIC = "transaction-created";

    private final KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate;

    public TransactionEventProducer(
            KafkaTemplate<String, TransactionCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishTransactionCreatedEvent(
            TransactionCreatedEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.getTransactionId(),
                event
        );

        System.out.println(
                "Transaction event published: "
                        + event.getTransactionId()
        );
    }
}