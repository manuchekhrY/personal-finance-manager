package io.github.dto;

import io.github.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AccountDTO {

    private final int id;
    private String name;
    private AccountType type;
    private String currency;
    private BigDecimal balance;
    private final LocalDate creationDate;

    public AccountDTO(int id, String name, AccountType type,
                      String currency, BigDecimal balance) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.balance = balance;
        this.creationDate = LocalDate.now();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AccountType getType() {
        return type;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
