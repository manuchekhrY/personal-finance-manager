package io.github.model;

import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;
import io.github.util.AccountValidator;
import io.github.util.TransactionValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Transaction {

    private final int id;
    private final TransactionType type;
    private final TransactionCategory category;
    private final LocalDate date;
    private final BigDecimal amount;
    private final String description;

    private final Account account;

    public Transaction(
            int id, TransactionType type, TransactionCategory category,
            BigDecimal amount, String description, Account account) {

        amount = AccountValidator.normalizeAmount(amount);
        AccountValidator.nonNegativeBalance(amount);
        TransactionValidator.validateCategory(category, type);

        this.id = id;
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null");
        this.category = category;
        this.date = LocalDate.now();
        this.amount = amount;
        this.description = description;
        this.account = account;
    }

    public int getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Account getAccount() {
        return account;
    }

    @Override
    public String toString() {
        return "Transaction{" +
               "id=" + id +
               ", type=" + type +
               ", category=" + category +
               ", date=" + date +
               ", amount=" + amount +
               ", description='" + description + '\'' +
               ", account=" + account +
               '}';
    }
}
