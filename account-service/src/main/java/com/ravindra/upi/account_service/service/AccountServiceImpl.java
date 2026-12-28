
package com.ravindra.upi.account_service.service;

import com.ravindra.upi.account_service.client.CustomerClient;
import com.ravindra.upi.account_service.dto.AccountLookupResponseDto;
import com.ravindra.upi.account_service.dto.AccountResponseDto;
import com.ravindra.upi.account_service.dto.CustomerResponseDto;
import com.ravindra.upi.account_service.entity.Account;
import com.ravindra.upi.account_service.exception.AccountNotFoundException;
import com.ravindra.upi.account_service.repository.AccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerServiceGateway customerServiceGateway;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            CustomerClient customerClient,
            CustomerServiceGateway customerServiceGateway) {

        this.accountRepository = accountRepository;
        this.customerServiceGateway = customerServiceGateway;
    }

    @Override
    public Account createAccount(Account account) {

        if (accountRepository.existsByAccountNumber(
                account.getAccountNumber())) {

            throw new RuntimeException(
                    "Account number already exists");
        }

        return accountRepository.save(account);
    }

    @Override
    public AccountResponseDto getAccountById(Long id) {

        Account account = findAccountEntityById(id);

        CustomerResponseDto customer =
                customerServiceGateway.getCustomerById(
                        account.getCustomerId());

        AccountResponseDto response = new AccountResponseDto();

        response.setId(account.getId());
        response.setCustomerId(account.getCustomerId());
        response.setAccountNumber(account.getAccountNumber());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setStatus(account.getStatus());
        response.setCustomer(customer);

        return response;
    }

    @Override
    public AccountResponseDto getAccountByAccountNumberAndIfscCode(
            String accountNumber, String ifscCode) {

        Account account = accountRepository
                .findByAccountNumberAndIfscCode(
                        accountNumber, ifscCode)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found for given Account Number and IFSC Code"));

        CustomerResponseDto customer =
                customerServiceGateway.getCustomerById(
                        account.getCustomerId());

        AccountResponseDto response = new AccountResponseDto();

        response.setId(account.getId());
        response.setCustomerId(account.getCustomerId());
        response.setAccountNumber(account.getAccountNumber());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setStatus(account.getStatus());
        response.setCustomer(customer);

        return response;
    }

    @Override
    public Account getAccountEntityByAccountNumber(
            String accountNumber) {

        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found: " + accountNumber));
    }

    @Override
    public AccountResponseDto getAccountByAccountNumber(
            String accountNumber) {

        Account account = getAccountEntityByAccountNumber(
                accountNumber);

        CustomerResponseDto customer =
                customerServiceGateway.getCustomerById(
                        account.getCustomerId());

        AccountResponseDto response = new AccountResponseDto();

        response.setId(account.getId());
        response.setCustomerId(account.getCustomerId());
        response.setAccountNumber(account.getAccountNumber());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setStatus(account.getStatus());
        response.setCustomer(customer);

        return response;
    }

    @Override
    public AccountLookupResponseDto getAccountLookup(
            String accountNumber,
            String ifscCode) {

        Account account = accountRepository
                .findByAccountNumberAndIfscCode(
                        accountNumber, ifscCode)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Receiver account not found"));

        CustomerResponseDto customer =
                customerServiceGateway.getCustomerById(
                        account.getCustomerId());

        String maskedAccountNumber =
                "XXXXXX" + account.getAccountNumber()
                        .substring(account.getAccountNumber().length() - 4);

        AccountLookupResponseDto response =
                new AccountLookupResponseDto();

        response.setAccountHolderName(customer.getFullName());
        response.setMaskedAccountNumber(maskedAccountNumber);
        response.setBankName(account.getBankName());
        response.setIfscCode(account.getIfscCode());
        response.setAccountStatus(account.getStatus());

        return response;
    }

    @Override
    public Page<Account> getAllAccount(Pageable pageable) {

        return accountRepository.findAll(pageable);
    }

    @Override
    public Account updateAccount(Long id, Account account) {

        Account existingAccount = findAccountEntityById(id);

        existingAccount.setCustomerId(account.getCustomerId());
        existingAccount.setAccountNumber(account.getAccountNumber());
        existingAccount.setAccountType(account.getAccountType());
        existingAccount.setBalance(account.getBalance());
        existingAccount.setStatus(account.getStatus());

        return accountRepository.save(existingAccount);
    }

    @Override
    public void deleteAccount(Long id) {

        Account existingAccount = findAccountEntityById(id);

        accountRepository.delete(existingAccount);
    }

    private Account findAccountEntityById(Long id) {

        return accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account id not found " + id));
    }

    // Individual Debit
    @Transactional
    public void debitBalance(
            String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        int updatedRows = accountRepository.debitBalance(
                accountNumber, amount);

        if (updatedRows == 0) {
            throw new RuntimeException(
                    "Debit failed: Account not found, inactive or insufficient balance");
        }
    }

    // Individual Credit
    @Transactional
    public void creditBalance(
            String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        int updatedRows = accountRepository.creditBalance(
                accountNumber, amount);

        if (updatedRows == 0) {
            throw new RuntimeException(
                    "Credit failed: Account not found or inactive");
        }
    }

    // Complete Payment Transfer
    @Transactional
    @Override
    public void transferAmount(
            String senderAccountNumber,
            String receiverAccountNumber,
            BigDecimal amount) {

        validateAmount(amount);

        if (senderAccountNumber == null ||
                receiverAccountNumber == null ||
                senderAccountNumber.isBlank() ||
                receiverAccountNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Account numbers cannot be empty");
        }

        if (senderAccountNumber.equals(receiverAccountNumber)) {
            throw new IllegalArgumentException(
                    "Sender and receiver account cannot be same");
        }

        // Debit Sender
        int debitRows = accountRepository.debitBalance(
                senderAccountNumber, amount);

        if (debitRows == 0) {
            throw new RuntimeException(
                    "Debit failed: Account not found, inactive or insufficient balance");
        }

        // Credit Receiver
        int creditRows = accountRepository.creditBalance(
                receiverAccountNumber, amount);

        if (creditRows == 0) {
            throw new RuntimeException(
                    "Credit failed: Receiver account not found or inactive");
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }
    }
}
