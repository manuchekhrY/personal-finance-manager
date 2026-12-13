package io.github.util;

import java.math.BigDecimal;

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

    public static void positiveOperation(BigDecimal operation) {
        if(operation.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Financial operation amount cannot be negative");
        }
    }

}
