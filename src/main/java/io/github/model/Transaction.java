package io.github.model;

import io.github.enums.Currency;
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
    private final Currency currency;

    private final int accountId;

    private final Integer transferId;

    public Transaction(
            int id, TransactionType type, TransactionCategory category, LocalDate date,
            BigDecimal amount, String description, int accountId, Currency currency, Integer transferId) {

        amount = AccountValidator.normalizeAmount(amount);
        AccountValidator.positiveOperation(amount);

        this.id = id;
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null");
        this.category = Objects.requireNonNull(category, "Transaction category cannot be null");
        this.date = Objects.requireNonNull(date, "Transaction date cannot be null");
        this.amount = amount;
        this.description = description;
        this.accountId = accountId;
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null");
        this.transferId = transferId;

        TransactionValidator.validateTransferType(category, type, transferId);
        TransactionValidator.validateDate(date);
    }

    public Transaction(
            int id, TransactionType type, TransactionCategory category, LocalDate date,
            BigDecimal amount, String description, int accountId, Currency currency) {
        this(id, type, category, date, amount,
                description, accountId, currency, null);
    }

    public int getId() {
        return id;
    }

    public Integer getTransferId() {
        return transferId;
    }

    public TransactionType getType() {
        return type;
    }

    public Currency getCurrency() {
        return currency;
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

    public int getAccountId() {
        return accountId;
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
               ", currency=" + currency +
               ", accountId=" + accountId +
               ", transferId=" + transferId +
               '}';
    }
}
