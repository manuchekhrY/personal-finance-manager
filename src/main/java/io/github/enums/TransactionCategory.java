package io.github.enums;

public enum TransactionCategory {

    SALARY(TransactionType.INCOME),
    TRANSPORT(TransactionType.EXPENSE),
    GROCERIES(TransactionType.EXPENSE),
    OTHER_INCOME(TransactionType.INCOME),
    OTHER_EXPENSE(TransactionType.EXPENSE);

    private final TransactionType type;

    TransactionCategory(TransactionType type) {
        this.type = type;
    }
    public TransactionType getType() {
        return type;
    }
}
