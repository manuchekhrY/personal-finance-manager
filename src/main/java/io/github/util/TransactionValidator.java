package io.github.util;

import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;

import java.time.LocalDate;

public final class TransactionValidator {

    private TransactionValidator() {}

    public static void validateBudgetCategory(TransactionCategory category) {
        if(category.getType() != TransactionType.EXPENSE)
            throw new IllegalArgumentException("Only expense categories are supported");
    }

    public static void validateTransferType(
            TransactionCategory category,
            TransactionType type,
            Integer transferId
    ) {


        boolean isTransfer = type == TransactionType.TRANSFER_IN
                             || type == TransactionType.TRANSFER_OUT;

        if(transferId != null) {
            if(transferId <= 0) {
                throw new IllegalArgumentException("Invalid transfer id: " + transferId);
            }
            if(!isTransfer) {
                throw new IllegalArgumentException("Invalid transaction type");
            }
        } else if (isTransfer) {
            throw  new IllegalArgumentException("Invalid transaction type");
        }


        if(!(category.getType() == type)) {
            throw new IllegalArgumentException("Invalid category type");
        }
    }

    public static void validateDate(LocalDate date) {
        if(date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date");
        }
    }

    public static void validateSameCurrency(Currency first, Currency second) {
        if(first != second) {
            throw new IllegalArgumentException("Currencies don't match");
        }
    }

    public static void validateDifferentIds(int first, int second) {
        if(first == second) {
            throw new IllegalArgumentException("Account ids must be different");
        }
    }

}
