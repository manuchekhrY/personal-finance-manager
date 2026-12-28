package io.github.service;

import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;
import io.github.model.Account;
import io.github.model.Transaction;
import io.github.util.TransactionValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class TransactionService {

    private final AccountService accountService;
    private final List<Transaction> transactionHistory;

    private int nextTransactionId = 1;
    private int nextTransferId = 1;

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

    public int transfer(int fromAccountId, int toAccountId, BigDecimal amount, LocalDate date, String description) {

        Account from = accountService.getAccountById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException(
                "Account not found with ID: " + fromAccountId
        ));
        Account to = accountService.getAccountById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException(
                "Account not found with ID: " + toAccountId
        ));

        TransactionValidator.validateDifferentIds(from.getId(), to.getId());
        TransactionValidator.validateSameCurrency(from.getCurrency(), to.getCurrency());

        int outgoingId = nextTransactionId;
        int incomingId = nextTransactionId + 1;
        int transferId = nextTransferId;

        Transaction transactionFrom = new Transaction(
                outgoingId, TransactionType.TRANSFER_OUT, TransactionCategory.TRANSFER_OUT,
                date, amount, description, fromAccountId, from.getCurrency(), transferId
        );

        Transaction transactionTo = new Transaction(
                incomingId, TransactionType.TRANSFER_IN, TransactionCategory.TRANSFER_IN,
                date, amount, description, toAccountId, to.getCurrency(),  transferId
        );

        from.withdraw(amount);
        to.deposit(amount);

        saveTransaction(transactionFrom);
        saveTransaction(transactionTo);

        nextTransactionId += 2;
        nextTransferId++;

        return transferId;
    }

    public List<Transaction> getTransactionsByTransferId(int transferId) {

        List<Transaction> transactions = new ArrayList<>();
        for (Transaction transaction : transactionHistory) {
            if (Objects.equals(transaction.getTransferId(), transferId)) {
                transactions.add(transaction);
            }
        }

        return transactions;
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
        return List.copyOf(transactionHistory);
    }

    private void saveTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

}
