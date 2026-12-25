package io.github.service;

import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;
import io.github.model.Account;
import io.github.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class TransactionService {

    private final AccountService accountService;
    private final List<Transaction> transactionHistory;
    private int nextTransactionId = 1;

    public TransactionService(AccountService accountService) {
        this.accountService = Objects.requireNonNull(accountService);
        this.transactionHistory = new ArrayList<>();
    }

    public Transaction income(TransactionCategory category, LocalDate date,
                              BigDecimal amount, String description, int accountId) {

        Account account = accountService.getAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found with ID: " + accountId
                ));
        Transaction transaction = new Transaction(nextTransactionId, TransactionType.INCOME,
                category, date, amount, description, accountId, account.getCurrency());

        account.deposit(amount);
        nextTransactionId++;

        saveTransaction(transaction);

        return transaction;
    }

    public Transaction expense(TransactionCategory category, LocalDate date, BigDecimal amount,
                               String description, int accountId) {
        Account account = accountService.getAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found with ID: " + accountId
                ));

        Transaction transaction = new Transaction(nextTransactionId, TransactionType.EXPENSE,
                category, date, amount, description, accountId, account.getCurrency());

        account.withdraw(amount);
        nextTransactionId++;

        saveTransaction(transaction);

        return transaction;
    }

    public List<Transaction> getTransactionOfAccount(int accountId) {

        List<Transaction> transactions = new ArrayList<>();
        for (Transaction transaction : transactionHistory) {
            if (transaction.getAccountId() == accountId) {
                transactions.add(transaction);
            }
        }

        return transactions;
    }

    public Optional<Transaction> getTransactionById(int transactionId) {

        for (Transaction transaction : transactionHistory) {
            if (transaction.getId() == transactionId) {
                return Optional.of(transaction);
            }
        }

        return Optional.empty();
    }

    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactionHistory);
    }

    private void saveTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

}
