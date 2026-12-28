
package com.ravindra.upi.payment.event;

import com.ravindra.upi.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {

    private final PaymentService paymentService;

    public PaymentEventConsumer(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @KafkaListener(
            topics = "transaction-created",
            groupId = "payment-group"
    )
    public void consumeTransactionCreatedEvent(
            TransactionCreatedEvent event) {

        System.out.println(
                "Transaction event received: "
                        + event.getTransactionId()
        );

        paymentService.processTransactionEvent(event);
    }
}
