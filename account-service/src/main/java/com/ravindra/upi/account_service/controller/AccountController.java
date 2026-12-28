
package com.ravindra.upi.account_service.controller;

import com.ravindra.upi.account_service.dto.AccountLookupResponseDto;
import com.ravindra.upi.account_service.dto.AccountResponseDto;
import com.ravindra.upi.account_service.dto.BalanceUpdateRequestDto;
import com.ravindra.upi.account_service.dto.TransferRequestDto;
import com.ravindra.upi.account_service.entity.Account;
import com.ravindra.upi.account_service.service.AccountService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Create Account
    @PostMapping
    public ResponseEntity<Account> createAccount(
            @RequestBody Account account) {

        Account createdAccount = accountService.createAccount(account);

        return new ResponseEntity<>(createdAccount, HttpStatus.CREATED);
    }

    // Get Account By ID
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDto> getAccountById(
            @PathVariable Long id) {

        AccountResponseDto account = accountService.getAccountById(id);

        return ResponseEntity.ok(account);
    }

    // Account Lookup
    @GetMapping("/lookup")
    public ResponseEntity<AccountLookupResponseDto> getAccountLookup(
            @RequestParam String accountNumber,
            @RequestParam String ifscCode) {

        AccountLookupResponseDto response =
                accountService.getAccountLookup(accountNumber, ifscCode);

        return ResponseEntity.ok(response);
    }

    // Get Account By Account Number
    @GetMapping("/by-number/{accountNumber}")
    public ResponseEntity<AccountResponseDto> getAccountByAccountNumber(
            @PathVariable String accountNumber) {

        AccountResponseDto account =
                accountService.getAccountByAccountNumber(accountNumber);

        return ResponseEntity.ok(account);
    }

    // Get All Accounts - Pagination
    @GetMapping
    public ResponseEntity<Page<Account>> getAllAccount(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Account> accounts = accountService.getAllAccount(pageable);

        return ResponseEntity.ok(accounts);
    }

    // Update Account
    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable Long id,
            @RequestBody Account account) {

        Account updatedAccount = accountService.updateAccount(id, account);

        return ResponseEntity.ok(updatedAccount);
    }

    // Delete Account
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccount(@PathVariable Long id) {

        accountService.deleteAccount(id);

        return ResponseEntity.ok("Account deleted successfully");
    }

    // Debit Balance
    @PostMapping("/debit")
    public ResponseEntity<String> debitBalance(
            @RequestBody BalanceUpdateRequestDto request) {

        accountService.debitBalance(
                request.getAccountNumber(),
                request.getAmount()
        );

        return ResponseEntity.ok("Amount debited successfully");
    }

    // Credit Balance
    @PostMapping("/credit")
    public ResponseEntity<String> creditBalance(
            @RequestBody BalanceUpdateRequestDto request) {

        accountService.creditBalance(
                request.getAccountNumber(),
                request.getAmount()
        );

        return ResponseEntity.ok("Amount credited successfully");
    }

    // Transfer Amount - Debit + Credit
    @PostMapping("/transfer")
    public ResponseEntity<String> transferAmount(
            @RequestBody TransferRequestDto request) {

        accountService.transferAmount(
                request.getSenderAccountNumber(),
                request.getReceiverAccountNumber(),
                request.getAmount()
        );

        return ResponseEntity.ok(
                "Amount transferred successfully");
    }
}
