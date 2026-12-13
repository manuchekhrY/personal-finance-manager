package io.github.service;

import io.github.model.Account;

import java.util.*;

public class AccountService {

    private final Map<Integer ,Account> accounts;
    private int accountID = 1;

    public AccountService() {
        accounts = new HashMap<>();
    }

    public void createAccount(Account account) {
        accounts.put(accountID, account);
        accountID++;
    }

    public Map<Integer, Account> getAllAccounts() {
        return Collections.unmodifiableMap(accounts);
    }

    public Optional<Account> getAccountById(int id) {
        return Optional.ofNullable(accounts.get(id));
    }

}
