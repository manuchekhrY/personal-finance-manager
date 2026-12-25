package io.github.service;

import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;
import io.github.model.Account;
import io.github.model.Transaction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionService {

    private final AccountService accountService;
    private final List<Transaction> transactionHistory;
    private static int nextTransactionId = 1;

    public TransactionService(AccountService accountService) {
        this.accountService = accountService;
        this.transactionHistory = new ArrayList<>();
    }

    public Transaction income(TransactionCategory category,
                              BigDecimal amount, String description, int accountId) {

        Account account = accountService.getAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found with ID: " + accountId
                ));
        Transaction transaction = new Transaction(
                nextTransactionId, TransactionType.INCOME, category, amount, description, accountId);
        nextTransactionId++;

        account.deposit(amount);

        saveTransaction(transaction);

        return transaction;
    }

    public Transaction expense(TransactionCategory category, BigDecimal amount,
                               String description, int accountId) {
        Account account = accountService.getAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found with ID: " + accountId
                ));

        Transaction transaction = new Transaction(nextTransactionId, TransactionType.EXPENSE,
                category, amount, description, accountId);
        nextTransactionId++;

        account.withdraw(amount);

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
        return Optional.ofNullable(transactionHistory.get(transactionId));
    }

    public List<Transaction> getAllTransactions() {
        return transactionHistory;
    }

    public void saveTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

}
