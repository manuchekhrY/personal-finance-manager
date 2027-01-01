package io.github.model;

import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.util.AccountValidator;
import io.github.util.TransactionValidator;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

public class Budget {

    private final int id;
    private final TransactionCategory category;
    private final Currency currency;
    private final YearMonth yearMonth;
    private BigDecimal limit;

    public Budget(int id, TransactionCategory category, Currency currency,
                  YearMonth yearMonth, BigDecimal limit) {

        limit = AccountValidator.normalizeAmount(limit);
        AccountValidator.positiveOperation(limit);

        this.id = id;
        this.category = Objects.requireNonNull(category, "Budget category cannot be null");
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null");
        this.yearMonth = Objects.requireNonNull(yearMonth, "Year month cannot be null");
        this.limit = limit;

        TransactionValidator.validateBudgetCategory(category);
    }

    public void updateLimit(BigDecimal amount) {

        amount = AccountValidator.normalizeAmount(amount);
        AccountValidator.positiveOperation(amount);

        this.limit = amount;
    }

    public int getId() {
        return id;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public Currency getCurrency() {
        return currency;
    }

    public YearMonth getYearMonth() {
        return yearMonth;
    }

    public BigDecimal getLimit() {
        return limit;
    }

    @Override
    public String toString() {
        return "Budget{" +
               "id=" + id +
               ", category=" + category +
               ", currency=" + currency +
               ", yearMonth=" + yearMonth +
               ", limit=" + limit +
               '}';
    }
}
