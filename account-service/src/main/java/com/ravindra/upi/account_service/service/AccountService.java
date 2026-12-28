
package com.ravindra.upi.account_service.service;

import com.ravindra.upi.account_service.dto.AccountLookupResponseDto;
import com.ravindra.upi.account_service.dto.AccountResponseDto;
import com.ravindra.upi.account_service.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface AccountService {

    Account createAccount(Account account);

    AccountResponseDto getAccountById(Long id);

    void debitBalance(String accountNumber, BigDecimal amount);

    void creditBalance(String accountNumber, BigDecimal amount);

    AccountResponseDto getAccountByAccountNumberAndIfscCode(
            String accountNumber,
            String ifscCode
    );

    Account getAccountEntityByAccountNumber(String accountNumber);

    AccountResponseDto getAccountByAccountNumber(String accountNumber);

    AccountLookupResponseDto getAccountLookup(
            String accountNumber,
            String ifscCode
    );

    Page<Account> getAllAccount(Pageable pageable);

    Account updateAccount(Long id, Account account);

    void deleteAccount(Long id);

    // Complete Payment Transfer
    void transferAmount(
            String senderAccountNumber,
            String receiverAccountNumber,
            BigDecimal amount
    );
}
