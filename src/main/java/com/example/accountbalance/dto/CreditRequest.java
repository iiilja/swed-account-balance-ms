package com.example.accountbalance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreditRequest(
        @NotBlank String currency,
        @NotNull @DecimalMin(value = "0.0001") BigDecimal amount
) {
}
