package io.github.util;

import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;

import java.time.LocalDate;

public final class TransactionValidator {

    private TransactionValidator() {}

    public static void validateTransferType(
            TransactionCategory category,
            TransactionType type,
            Integer transferId
    ) {

        if(transferId != null) {
            if(type == TransactionType.EXPENSE || type == TransactionType.INCOME) {
                throw new IllegalArgumentException("Invalid transaction type");
            }
        } else if (type == TransactionType.TRANSFER_IN || type == TransactionType.TRANSFER_OUT) {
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

}
