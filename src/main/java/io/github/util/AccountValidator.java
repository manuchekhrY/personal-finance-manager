package io.github.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class AccountValidator {

    private AccountValidator() {}

    public static void validateAccountName(String accountName) {

        if(accountName == null || accountName.isBlank()) {
            throw new IllegalArgumentException("Account name cannot be null or blank");
        }
    }

    public static void nonNegativeBalance(BigDecimal balance) {
        if(balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
    }

    public static BigDecimal normalizeAmount(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount cannot be null");
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static void positiveOperation(BigDecimal operation) {
        if(operation.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Financial operation amount must be positive");
        }
    }

}
