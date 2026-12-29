package io.github.service;

import io.github.enums.Currency;
import io.github.enums.TransactionType;
import io.github.model.Transaction;

import java.math.BigDecimal;
import java.security.InvalidParameterException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

public class ReportService {

    private final TransactionService transactionService;

    public ReportService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public BigDecimal getTotalIncome(Currency currency, LocalDate from, LocalDate to, int accountId) {

        validateCurrency(currency, from, to);

        List<Transaction> transactions = transactionService.getTransactionOfAccount(accountId);

        return transactions.stream()
                .filter(filterCurrencyAndDates(currency, from, to, TransactionType.INCOME))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalExpenses(Currency currency, LocalDate from, LocalDate to, int accountId) {

        validateCurrency(currency, from, to);

        List<Transaction> transactions = transactionService.getTransactionOfAccount(accountId);

        return transactions.stream()
                .filter(filterCurrencyAndDates(currency, from, to, TransactionType.EXPENSE))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }

    public BigDecimal getNetCashFlow(Currency currency, LocalDate from, LocalDate to, int accountId) {
        return getTotalIncome(currency, from, to, accountId).subtract(getTotalExpenses(currency, from, to, accountId));
    }

    public void validateCurrency(Currency currency, LocalDate from, LocalDate to) {
        if(currency == null) {
            throw new InvalidParameterException("Currency must not be null");
        }
        if(from == null || to == null) {
            throw new InvalidParameterException("From/To Date must not be null");
        }
        if(from.isAfter(to)) {
            throw new InvalidParameterException("From date must not be after To date");
        }
    }

    public Predicate<Transaction> filterCurrencyAndDates(Currency currency, LocalDate from, LocalDate to, TransactionType type) {
        return transaction ->
                currency.equals(transaction.getCurrency())
                && !transaction.getDate().isBefore(from)  && !transaction.getDate().isAfter(to)
                && transaction.getType() == type;
    }

}
