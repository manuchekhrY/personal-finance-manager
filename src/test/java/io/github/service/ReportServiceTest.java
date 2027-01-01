package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.model.Account;
import io.github.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {

    private TransactionService transactionService;
    private ReportService reportService;
    private AccountService accountService;

    private Account account;
    private Account secondAccount;
    private LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        transactionService = new TransactionService(accountService);
        reportService = new ReportService(transactionService);

        account = accountService.createAccount("User", new BigDecimal("1100.00"),
                AccountType.BANK, Currency.PLN);

        secondAccount = accountService.createAccount("User2", new BigDecimal("900.00"),
                AccountType.CASH, Currency.PLN);
    }


    private void recordIncome(Account target, String amount, LocalDate date) {
        transactionService.income(
                TransactionCategory.SALARY,
                date,
                new BigDecimal(amount),
                "Test income",
                target.getId()
        );
    }

    private void recordExpense(Account target, String amount,
                               LocalDate date, TransactionCategory category) {
        transactionService.expense(
                category,
                date,
                new BigDecimal(amount),
                "Test expense",
                target.getId()
        );
    }

    @Test
    void shouldCalculateTotalIncome() {

        recordIncome(account, "1000.00",  today);
        recordIncome(account, "800.00",  today);

        recordIncome(account, "500.00", today.minusDays(1));

        recordExpense(account, "500.00", today, TransactionCategory.TRANSPORT);

        BigDecimal total = reportService.getTotalIncome(account.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("1800.00"), total);

    }

    @Test
    void shouldCalculateTotalExpenses() {

        recordExpense(account, "160.00",  today,  TransactionCategory.TRANSPORT);
        recordExpense(account, "40.00",  today,  TransactionCategory.TRANSPORT);
        recordExpense(account, "150.00",  today,  TransactionCategory.SUBSCRIPTION);

        recordExpense(account, "50.00",  today.minusDays(1), TransactionCategory.ENTERTAINMENT);

        recordIncome(account, "500.00", today);

        BigDecimal total = reportService.getTotalExpenses(account.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("350.00"), total);
    }

    @Test
    void shouldIncludeIncomeOnBothDateBoundaries() {

        recordIncome(account, "100.00",  LocalDate.of(2026,12,8));
        recordIncome(account, "300.00",  LocalDate.of(2026,12,10));
        recordIncome(account, "500.00",  LocalDate.of(2026,12,15));
        recordIncome(account, "200.00",  LocalDate.of(2026,12,20));
        recordIncome(account, "700.00",  LocalDate.of(2026,12,22));

        BigDecimal total = reportService.getTotalIncome(account.getCurrency(), LocalDate.of(2026,12,10),
                LocalDate.of(2026,12,20));

        assertEquals(new BigDecimal("1000.00"), total);
    }

    @Test
    void shouldIgnoreTransferTransactions() {

        recordIncome(account, "600.00", today);
        recordIncome(secondAccount, "300.00", today);
        recordExpense(secondAccount, "400.00", today, TransactionCategory.OTHER_EXPENSE);

        transactionService.transfer(account.getId(), secondAccount.getId(),
                new BigDecimal("100.00"), today, "transfer");

        BigDecimal total = reportService.getTotalIncome(account.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("900.00"), total);

        total = reportService.getTotalExpenses(secondAccount.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("400.00"), total);

        total = reportService.getNetCashFlow(secondAccount.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("500.00"), total);
    }

    @Test
    void shouldExcludeTransactionsInOtherCurrencies() {

        Account thirdAccount = accountService.createAccount("User3", new BigDecimal("900.00"),
                AccountType.CASH, Currency.USD);

        recordIncome(account, "1000.00", today);
        recordIncome(secondAccount, "500.00", today);
        recordExpense(account, "300.00", today,  TransactionCategory.SUBSCRIPTION);

        recordIncome(thirdAccount, "400.00", today);
        recordExpense(thirdAccount, "500.00", today, TransactionCategory.GROCERIES);

        BigDecimal total = reportService.getTotalIncome(account.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("1500.00"), total);

        total = reportService.getTotalExpenses(account.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("300.00"), total);
    }

    @ParameterizedTest
    @CsvSource({
            "1000.00, 200.00, 800.00",
            "1000.00, 1000.00, 0.00",
            "1000.00, 1150.00, -150.00"
    })
    void shouldCalculateNetCashFlow(String income, String expense, String expected) {

        recordIncome(account, income, today);
        recordExpense(account, expense, today,  TransactionCategory.OTHER_EXPENSE);

        BigDecimal total = reportService.getNetCashFlow(account.getCurrency(), today, today);

        assertEquals(new BigDecimal(expected), total);
    }

    @Test
    void shouldRejectInvalidDateRange() {

        recordIncome(account, "1000.00",  today);

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalIncome(account.getCurrency(), today, today.minusDays(1)));
    }

    @Test
    void shouldReturnZeroWhenNoTransactionsMatch() {

        recordIncome(account, "1000.00", today);

        BigDecimal total = reportService.getTotalExpenses(account.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("0.00"), total);
    }

    @Test
    void shouldReturnZeroForEmptyHistory() {
        BigDecimal total = reportService.getTotalExpenses(account.getCurrency(), today, today.plusDays(1));

        assertEquals(new BigDecimal("0.00"), total);
    }


    @Test
    void shouldRejectNullReportParameters() {

        recordIncome(account, "1000.00", LocalDate.now());

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalExpenses(null, today, today.plusDays(1)));
        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalExpenses(account.getCurrency(), null, today.plusDays(1)));
        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalExpenses(account.getCurrency(), today, null));
    }

    @Test
    void shouldPreserveAccountBalancesAndTransactionHistory() {

        LocalDate today = LocalDate.now();

        recordIncome(account, "725.00", today);

        recordExpense(secondAccount, "150.00", today,
                TransactionCategory.GROCERIES);

        transactionService.transfer(
                account.getId(),
                secondAccount.getId(),
                new BigDecimal("100.00"),
                today,
                "Test transfer"
        );

        BigDecimal firstBalanceBefore = account.getBalance();
        BigDecimal secondBalanceBefore = secondAccount.getBalance();

        List<Transaction> historyBefore =
                transactionService.getAllTransactions();

        reportService.getTotalIncome(Currency.PLN, today, today);
        reportService.getTotalExpenses(Currency.PLN, today, today);
        reportService.getNetCashFlow(Currency.PLN, today, today);
        reportService.getExpensesByCategory(Currency.PLN, today, today);

        assertEquals(firstBalanceBefore, account.getBalance());
        assertEquals(secondBalanceBefore, secondAccount.getBalance());

        assertEquals(historyBefore,
                transactionService.getAllTransactions());
    }

    @Test
    void shouldGroupExpensesByCategory() {

        Account thirdAccount = accountService.createAccount("User3", new BigDecimal("900.00"),
                AccountType.CASH, Currency.EUR);

        recordExpense(account, "160.00",  today,  TransactionCategory.TRANSPORT);
        recordExpense(account, "40.00",  today,  TransactionCategory.TRANSPORT);
        recordExpense(account, "150.00",  today,  TransactionCategory.SUBSCRIPTION);

        recordExpense(secondAccount, "90.00",  today,  TransactionCategory.SUBSCRIPTION);
        recordExpense(secondAccount, "400.00",  today,  TransactionCategory.GROCERIES);

        recordExpense(thirdAccount, "10.00",  today,  TransactionCategory.GROCERIES);

        Map<TransactionCategory, BigDecimal> map = reportService.getExpensesByCategory(account.getCurrency(), today, today.plusDays(10));

        Map<TransactionCategory, BigDecimal> expected = Map.of(
                TransactionCategory.TRANSPORT, new BigDecimal("200.00"),
                TransactionCategory.SUBSCRIPTION, new BigDecimal("240.00"),
                TransactionCategory.GROCERIES, new BigDecimal("400.00")
        );

        assertEquals(expected, map);

        assertEquals(3, map.size());
        assertEquals(new BigDecimal("240.00"), map.get(TransactionCategory.SUBSCRIPTION));
    }

    @Test
    void shouldIncludeExpensesOnBothDateBoundaries() {

        recordExpense(account, "200.00",  LocalDate.of(2026,12,1),  TransactionCategory.TRANSPORT);
        recordExpense(account, "350.00",  LocalDate.of(2026,12,16),  TransactionCategory.GROCERIES);

        recordExpense(account, "330.00",  LocalDate.of(2026,12,17),  TransactionCategory.ENTERTAINMENT);

        Map<TransactionCategory, BigDecimal> map = reportService.getExpensesByCategory(account.getCurrency(),
                LocalDate.of(2026,12,1), LocalDate.of(2026,12,16));

        Map<TransactionCategory, BigDecimal> expected = Map.of(
                TransactionCategory.TRANSPORT, new BigDecimal("200.00"),
                TransactionCategory.GROCERIES, new BigDecimal("350.00")
        );

        assertEquals(expected, map);

        assertEquals(new BigDecimal("200.00"), map.get(TransactionCategory.TRANSPORT));
        assertEquals(2, map.size());
    }

    @Test
    void shouldReturnEmptyMapWhenNoExpensesMatch() {

        Map<TransactionCategory, BigDecimal> map = reportService.getExpensesByCategory(Currency.EUR,
                today, today);

        assertEquals(Collections.emptyMap(), map);

        recordExpense(account, "550.00",  LocalDate.of(2026,12,17),  TransactionCategory.OTHER_EXPENSE);

        map = reportService.getExpensesByCategory(Currency.EUR,
                LocalDate.of(2026,12,1), LocalDate.of(2026,12,17));

        assertEquals(Collections.emptyMap(), map);
    }

    @Test
    void shouldExcludeTransfersAndIncomeFromCategoryReport() {

        recordIncome(account, "250.00", today);

        recordExpense(account, "500.00", today, TransactionCategory.TRANSPORT);

        transactionService.transfer(account.getId(), secondAccount.getId(),
                new BigDecimal("100.00"), today, "transfer");

        Map<TransactionCategory, BigDecimal> map = reportService.getExpensesByCategory(account.getCurrency(),
                today, today);

        assertEquals(1,  map.size());
        assertEquals(500, map.get(TransactionCategory.TRANSPORT).intValue());
    }

    @Test
    void shouldRejectNullCategoryReportParameters() {

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getExpensesByCategory(null, today, today.plusDays(1)));

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getExpensesByCategory(account.getCurrency(), null, today.plusDays(1)));
    }
}