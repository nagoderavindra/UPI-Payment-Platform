
package com.ravindra.upi.account_service.repository;

import com.ravindra.upi.account_service.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumberAndIfscCode(
            String accountNumber,
            String ifscCode
    );

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    // Atomic Debit
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Account a
            SET a.balance = a.balance - :amount
            WHERE a.accountNumber = :accountNumber
            AND a.status = 'ACTIVE'
            AND a.balance >= :amount
            """)
    int debitBalance(
            @Param("accountNumber") String accountNumber,
            @Param("amount") BigDecimal amount
    );

    // Atomic Credit
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Account a
            SET a.balance = a.balance + :amount
            WHERE a.accountNumber = :accountNumber
            AND a.status = 'ACTIVE'
            """)
    int creditBalance(
            @Param("accountNumber") String accountNumber,
            @Param("amount") BigDecimal amount
    );
}
