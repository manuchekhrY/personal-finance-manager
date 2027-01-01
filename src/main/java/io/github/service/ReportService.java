package io.github.service;

import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;
import io.github.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private final TransactionService transactionService;

    public ReportService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    private BigDecimal calculateBasedOnCriteria(Currency currency, LocalDate from, LocalDate to, TransactionType type) {

        List<Transaction> transactions = transactionService.getAllTransactions();

        return transactions.stream().filter(transaction ->
                        currency.equals(transaction.getCurrency())
                        && !transaction.getDate().isBefore(from) && !transaction.getDate().isAfter(to)
                        && transaction.getType() == type)
                .map(Transaction::getAmount).reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public Map<TransactionCategory, BigDecimal> getExpensesByCategory(
            Currency currency, LocalDate from, LocalDate to) {

        validateReportParameters(currency, from, to);

        List<Transaction> transactions = transactionService.getAllTransactions();

        return transactions.stream().filter(
                transaction -> currency.equals(transaction.getCurrency())
                               && !transaction.getDate().isBefore(from) && !transaction.getDate().isAfter(to)
                               && transaction.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(Transaction::getCategory,
                        Collectors.reducing(new BigDecimal("0.00"), Transaction::getAmount, BigDecimal::add)));

    }

    public BigDecimal getTotalIncome(Currency currency, LocalDate from, LocalDate to) {

        validateReportParameters(currency, from, to);

        return calculateBasedOnCriteria(currency, from, to, TransactionType.INCOME);
    }

    public BigDecimal getTotalExpenses(Currency currency, LocalDate from, LocalDate to) {

        validateReportParameters(currency, from, to);

        return calculateBasedOnCriteria(currency, from, to, TransactionType.EXPENSE);

    }

    public BigDecimal getNetCashFlow(Currency currency, LocalDate from, LocalDate to) {
        return getTotalIncome(currency, from, to).subtract(getTotalExpenses(currency, from, to));
    }

    private void validateReportParameters(Currency currency, LocalDate from, LocalDate to) {
        if(currency == null) {
            throw new IllegalArgumentException("Currency must not be null");
        }
        if(from == null || to == null) {
            throw new IllegalArgumentException("From/To Date must not be null");
        }
        if(from.isAfter(to)) {
            throw new IllegalArgumentException("From date must not be after To date");
        }
    }
}
