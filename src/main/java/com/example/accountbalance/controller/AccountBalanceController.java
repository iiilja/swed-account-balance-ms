package com.example.accountbalance.controller;

import com.example.accountbalance.dto.BalanceResponse;
import com.example.accountbalance.dto.CreditRequest;
import com.example.accountbalance.dto.DebitRequest;
import com.example.accountbalance.dto.ExchangeRequest;
import com.example.accountbalance.model.AccountBalance;
import com.example.accountbalance.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts/{accountId}")
public class AccountBalanceController {

    private final AccountService accountService;

    public AccountBalanceController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/credit")
    public ResponseEntity<AccountBalance> credit(@PathVariable String accountId,
                                                  @Valid @RequestBody CreditRequest request) {
        AccountBalance result = accountService.credit(accountId, request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/debit")
    public ResponseEntity<AccountBalance> debit(@PathVariable String accountId,
                                                 @Valid @RequestBody DebitRequest request) {
        AccountBalance result = accountService.debit(accountId, request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable String accountId) {
        BalanceResponse response = accountService.getBalance(accountId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/exchange")
    public ResponseEntity<BalanceResponse> exchange(@PathVariable String accountId,
                                                     @Valid @RequestBody ExchangeRequest request) {
        BalanceResponse response = accountService.exchange(accountId, request);
        return ResponseEntity.ok(response);
    }
}
