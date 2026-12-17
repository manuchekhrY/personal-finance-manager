package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.model.Account;

import java.math.BigDecimal;
import java.util.*;

public class AccountService {

    private final Map<Integer ,Account> accounts;
    private int nextAccountId = 1;

    public AccountService() {
        accounts = new HashMap<>();
    }

    public Account createAccount(String name, BigDecimal balance,
                              AccountType accountType, Currency currency) {

        Account account = new Account(nextAccountId, name, accountType, currency, balance);

        accounts.put(nextAccountId, account);
        nextAccountId++;
        return account;
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public Optional<Account> getAccountById(int id) {
        return Optional.ofNullable(accounts.get(id));
    }

}
