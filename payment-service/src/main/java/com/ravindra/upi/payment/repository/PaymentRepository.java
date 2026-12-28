
package com.ravindra.upi.payment.repository;

import com.ravindra.upi.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReference(String paymentReference);

    Optional<Payment> findByTransactionId(String transactionId);

    boolean existsByPaymentReference(String paymentReference);

    boolean existsByTransactionId(String transactionId);
}
