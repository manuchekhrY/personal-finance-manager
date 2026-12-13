package io.github.model;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.util.AccountValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class Account {

    private final int id;
    private String name;
    private final AccountType type;
    private final Currency currency;
    private BigDecimal balance;
    private final LocalDate creationDate;

    public Account(int id, String name, AccountType type,
                   Currency currency, BigDecimal balance) {

        AccountValidator.validateAccountName(name);
        AccountValidator.nonNegativeBalance(balance);

        this.id = id;
        this.name = name;
        this.balance = normalizeAmount(balance);
        this.creationDate = LocalDate.now();
        this.type = Objects.requireNonNull(type, "Account type cannot be null");
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null");
    }

    public BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    public void deposit(BigDecimal amount) {

        amount = normalizeAmount(amount);

        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount cannot be negative");
        }

        BigDecimal operation = balance.add(amount);
        AccountValidator.positiveOperation(operation);

        balance = operation;
    }

    public void withdraw(BigDecimal amount) {

        amount = normalizeAmount(amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdraw amount cannot be negative");
        }

        BigDecimal operation = balance.subtract(amount);
        AccountValidator.positiveOperation(operation);

        balance = operation;
    }

    public int getId() {
        return id;
    }

    public void rename(String newName) {
        AccountValidator.validateAccountName(newName);
        this.name = newName;
    }

    public String getName() {
        return name;
    }

    public AccountType getType() {
        return type;
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    @Override
    public String toString() {
        return "Account{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", type=" + type +
               ", currency=" + currency +
               ", balance=" + balance +
               ", creationDate=" + creationDate +
               '}';
    }
}
