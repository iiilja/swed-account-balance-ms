package com.example.accountbalance.service;

import com.example.accountbalance.config.ExchangeRateConfig;
import com.example.accountbalance.dto.BalanceResponse;
import com.example.accountbalance.dto.CreditRequest;
import com.example.accountbalance.dto.DebitRequest;
import com.example.accountbalance.dto.ExchangeRequest;
import com.example.accountbalance.exception.InsufficientFundsException;
import com.example.accountbalance.model.AccountBalance;
import com.example.accountbalance.repository.AccountBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AccountService {

    private final AccountBalanceRepository repository;
    private final ExternalLoggingService externalLoggingService;
    private final ExchangeRateConfig exchangeRateConfig;

    public AccountService(AccountBalanceRepository repository,
                          ExternalLoggingService externalLoggingService,
                          ExchangeRateConfig exchangeRateConfig) {
        this.repository = repository;
        this.externalLoggingService = externalLoggingService;
        this.exchangeRateConfig = exchangeRateConfig;
    }

    @Transactional
    public AccountBalance credit(String accountId, CreditRequest request) {
        String currency = request.currency().toUpperCase();
        validateCurrency(currency);

        AccountBalance balance = repository.findByAccountIdAndCurrency(accountId, currency)
                .orElseGet(() -> new AccountBalance(accountId, currency, BigDecimal.ZERO));

        balance.setAmount(balance.getAmount().add(request.amount()));
        return repository.save(balance);
    }

    @Transactional
    public AccountBalance debit(String accountId, DebitRequest request) {
        String currency = request.currency().toUpperCase();
        validateCurrency(currency);

        AccountBalance balance = repository.findByAccountIdAndCurrency(accountId, currency)
                .orElseThrow(() -> new InsufficientFundsException(
                        "No balance found for account " + accountId + " in " + currency));

        if (balance.getAmount().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds: available " + balance.getAmount() + " " + currency
                            + ", requested " + request.amount() + " " + currency);
        }

        balance.setAmount(balance.getAmount().subtract(request.amount()));
        AccountBalance saved = repository.save(balance);

        scheduleDebitLog();

        return saved;
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(String accountId) {
        var balances = repository.findByAccountId(accountId);
        Map<String, BigDecimal> balanceMap = new LinkedHashMap<>();
        for (AccountBalance b : balances) {
            balanceMap.put(b.getCurrency(), b.getAmount());
        }
        return new BalanceResponse(accountId, balanceMap);
    }

    @Transactional
    public BalanceResponse exchange(String accountId, ExchangeRequest request) {
        String from = request.fromCurrency().toUpperCase();
        String to = request.toCurrency().toUpperCase();
        validateCurrency(from);
        validateCurrency(to);

        if (from.equals(to)) {
            throw new IllegalArgumentException("Source and target currencies must be different");
        }

        AccountBalance sourceBalance = repository.findByAccountIdAndCurrency(accountId, from)
                .orElseThrow(() -> new InsufficientFundsException(
                        "No balance found for account " + accountId + " in " + from));

        if (sourceBalance.getAmount().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds: available " + sourceBalance.getAmount() + " " + from
                            + ", requested " + request.amount() + " " + from);
        }

        BigDecimal fromRate = exchangeRateConfig.getRate(from);
        BigDecimal toRate = exchangeRateConfig.getRate(to);
        BigDecimal convertedAmount = request.amount()
                .multiply(toRate)
                .divide(fromRate, 4, RoundingMode.HALF_UP);

        sourceBalance.setAmount(sourceBalance.getAmount().subtract(request.amount()));
        repository.save(sourceBalance);

        AccountBalance targetBalance = repository.findByAccountIdAndCurrency(accountId, to)
                .orElseGet(() -> new AccountBalance(accountId, to, BigDecimal.ZERO));
        targetBalance.setAmount(targetBalance.getAmount().add(convertedAmount));
        repository.save(targetBalance);

        return getBalance(accountId);
    }

    private void scheduleDebitLog() {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    externalLoggingService.logDebitOperation();
                } catch (Exception ignored) {
                    // already logged by ExternalLoggingService; debit committed successfully
                }
            }
        });
    }

    private void validateCurrency(String currency) {
        if (!exchangeRateConfig.isSupported(currency)) {
            throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
    }
}
