package com.example.accountbalance.dto;

import java.math.BigDecimal;
import java.util.Map;

public record BalanceResponse(
        String accountId,
        Map<String, BigDecimal> balances
) {
}
