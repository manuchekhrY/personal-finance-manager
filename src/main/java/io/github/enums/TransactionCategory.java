package io.github.enums;

public enum TransactionCategory {
    SALARY("income"),
    TRANSPORT("expense"),
    GROCERIES("expense"),
    OTHER("expense");

    private final String category;

    private TransactionCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return category;
    }
}
