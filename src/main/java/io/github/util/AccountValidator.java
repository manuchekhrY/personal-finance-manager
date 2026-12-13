package io.github.util;

import io.github.dto.AccountDTO;

import java.math.BigDecimal;

public final class AccountValidator {

    private AccountValidator() {}

    public static void validateAccountName(String accountName) {

        if(accountName == null || accountName.isEmpty()) {
            throw new IllegalArgumentException("Account name cannot be null or empty");
        }
    }

    public static void positiveBalance(BigDecimal balance) {
        if(balance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
    }

    public static void positiveOperation(int operation) {
        if(operation < 0) {
            throw new IllegalArgumentException("Financial operation amount cannot be negative");
        }
    }

}
