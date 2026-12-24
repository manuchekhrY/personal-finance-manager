package io.github.util;

import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;

public class TransactionValidator {

    public static void validateCategory(
            TransactionCategory category,
            TransactionType type
    ) {
        if(!category.getType().equals(type.getType())){
            throw new IllegalArgumentException("Invalid category type");
        }
    }

}
