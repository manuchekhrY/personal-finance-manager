package io.github.enums;

public enum TransactionType {

    EXPENSE("expense"),
    INCOME("income");

    private String type;

    private TransactionType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
