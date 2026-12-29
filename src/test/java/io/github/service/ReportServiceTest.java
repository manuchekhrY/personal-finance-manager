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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {

    private TransactionService transactionService;
    private ReportService reportService;
    private AccountService accountService;

    private Account account;
    private Account secondAccount;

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

    private void recordExpense(Account target, String amount, LocalDate date) {
        transactionService.expense(
                TransactionCategory.OTHER_EXPENSE,
                date,
                new BigDecimal(amount),
                "Test expense",
                target.getId()
        );
    }

    @Test
    void shouldCalculateTotalIncome() {

        BigDecimal total;

        recordIncome(account, "1000.00",  LocalDate.now());
        recordIncome(account, "800.00",  LocalDate.now());

        recordIncome(account, "500.00", LocalDate.now().minusDays(1));

        transactionService.expense(TransactionCategory.OTHER_EXPENSE, LocalDate.now(),//change expense
                new BigDecimal("500.00"), "Test expense", account.getId());

        total = reportService.getTotalIncome(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("1800.00"), total);

    }

    @Test
    void shouldCalculateTotalExpenses() {

        BigDecimal total;

        recordExpense(account, "200.00",  LocalDate.now());
        recordExpense(account, "150.00",  LocalDate.now());

        recordExpense(account, "50.00",  LocalDate.now().minusDays(1));

        recordIncome(account, "500.00", LocalDate.now());

        total = reportService.getTotalExpenses(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("350.00"), total);
    }

    @Test
    void shouldCalculateTotalOnExactlyBoundariesDates() {

        BigDecimal total;

        recordIncome(account, "100.00",  LocalDate.of(2026,12,8));
        recordIncome(account, "300.00",  LocalDate.of(2026,12,10));
        recordIncome(account, "500.00",  LocalDate.of(2026,12,15));
        recordIncome(account, "200.00",  LocalDate.of(2026,12,20));
        recordIncome(account, "700.00",  LocalDate.of(2026,12,22));

        total = reportService.getTotalIncome(account.getCurrency(), LocalDate.of(2026,12,10),
                LocalDate.of(2026,12,20));

        assertEquals(new BigDecimal("1000.00"), total);
    }

    @Test
    void shouldIgnoreTransferTransactions() {

        BigDecimal total;

        recordIncome(account, "600.00", LocalDate.now());
        recordIncome(secondAccount, "300.00", LocalDate.now());
        recordExpense(secondAccount, "400.00", LocalDate.now());

        transactionService.transfer(account.getId(), secondAccount.getId(),
                new BigDecimal("100.00"), LocalDate.now(), "transfer");

        total = reportService.getTotalIncome(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("900.00"), total);

        total = reportService.getTotalExpenses(secondAccount.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("400.00"), total);

        total = reportService.getNetCashFlow(secondAccount.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("500.00"), total);
    }

    @Test
    void shouldRejectCalculationBetweenDifferentCurrencies() {

        BigDecimal total;

        Account thirdAccount = accountService.createAccount("User3", new BigDecimal("900.00"),
                AccountType.CASH, Currency.USD);

        recordIncome(account, "1000.00", LocalDate.now());
        recordIncome(secondAccount, "500.00", LocalDate.now());
        recordExpense(account, "300.00", LocalDate.now());

        recordIncome(thirdAccount, "400.00", LocalDate.now());
        recordExpense(thirdAccount, "500.00", LocalDate.now());

        total = reportService.getTotalIncome(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("1500.00"), total);

        total = reportService.getTotalExpenses(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("300.00"), total);
    }

    @ParameterizedTest
    @CsvSource({
            "1000.00, 200.00, 800.00",
            "1000.00, 1000.00, 0.00",
            "1000.00, 1150.00, -150.00"
    })
    void shouldCalculateNetCashFlow(String income, String expense, String expected) {

        BigDecimal total;

        recordIncome(account, income, LocalDate.now());
        recordExpense(account, expense, LocalDate.now());

        total = reportService.getNetCashFlow(account.getCurrency(), LocalDate.now(), LocalDate.now());

        assertEquals(new BigDecimal(expected), total);
    }

    @Test
    void shouldRejectInvalidDateRange() {

        recordIncome(account, "1000.00",  LocalDate.now());

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalIncome(account.getCurrency(), LocalDate.now(),
                        LocalDate.now().minusDays(1)));
    }

    @Test
    void shouldReturnZeroForEmptyHistoryOrNoMatchingTransactions() {

        BigDecimal total;

        recordIncome(account, "1000.00", LocalDate.now());

        total = reportService.getTotalExpenses(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("0.00"), total);
    }

    @Test
    void shouldRejectNullReportParameters() {

        recordIncome(account, "1000.00", LocalDate.now());

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalExpenses(null, LocalDate.now(), LocalDate.now().plusDays(1)));
        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalExpenses(account.getCurrency(), null, LocalDate.now().plusDays(1)));
        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalExpenses(account.getCurrency(), LocalDate.now(), null));
    }

    @Test
    void creatingReportShouldNotModifyState() {

        BigDecimal total;

        recordIncome(account, "725.00",  LocalDate.now());
        recordIncome(account, "75.00",  LocalDate.now());

        BigDecimal originalBalance = account.getBalance();
        List<Transaction> historyBefore = transactionService.getAllTransactions();

        total = reportService.getTotalIncome(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1));

        assertEquals(new BigDecimal("800.00"), total);

        assertEquals(originalBalance, account.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());


    }

}