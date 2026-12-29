package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {

    private TransactionService transactionService;
    private ReportService reportService;
    private AccountService accountService;

    private Account account;
    private Account secondAccount;
    private BigDecimal total;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        transactionService = new TransactionService(accountService);
        reportService = new ReportService(transactionService);

        account = accountService.createAccount("User", new BigDecimal("1100.00"),
                AccountType.BANK, Currency.PLN);

        secondAccount = accountService.createAccount("User2", new BigDecimal("900.00"),
                AccountType.CASH, Currency.USD);
    }


    private void recordIncome(Account target, String amount) {
        transactionService.income(
                TransactionCategory.SALARY,
                LocalDate.now(),
                new BigDecimal(amount),
                "Test income",
                target.getId()
        );
    }

    private void recordExpense(Account target, String amount) {
        transactionService.expense(
                TransactionCategory.OTHER_EXPENSE,
                LocalDate.now(),
                new BigDecimal(amount),
                "Test income",
                target.getId()
        );
    }

    @Test
    void test() {
        recordIncome(account, "1000.00");
        recordIncome(account, "9000.00");
        transactionService.income(TransactionCategory.SALARY, LocalDate.now().minusDays(1),
                new BigDecimal("500.00"), "Test income", account.getId());

        transactionService.expense(TransactionCategory.GROCERIES, LocalDate.now(),
                new BigDecimal("500.00"), "Test income", account.getId());
        transactionService.expense(TransactionCategory.GROCERIES, LocalDate.now().minusDays(2),
                new BigDecimal("600.00"), "Test income", account.getId());

        BigDecimal a = reportService.getTotalIncome(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1), account.getId());
        System.out.println(a);
        BigDecimal d = reportService.getTotalExpenses(account.getCurrency(), LocalDate.now().minusDays(2), LocalDate.now().minusDays(1), account.getId());
        System.out.println(d);

        BigDecimal net = reportService.getNetCashFlow(account.getCurrency(), LocalDate.now().minusDays(2), LocalDate.now(), account.getId());
        System.out.println(net);

    }

    @Test
    void shouldCalculateTotalIncome() {

        recordIncome(account, "1000.00");
        recordIncome(account, "800.00");

        transactionService.income(TransactionCategory.SALARY, LocalDate.now().minusDays(1),
                new BigDecimal("500.00"), "Test income", account.getId());

        total = reportService.getTotalIncome(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1), account.getId());

        assertEquals(new BigDecimal("1800.00"), total);

    }

    @Test
    void shouldCalculateTotalOnExactlyBoundariesDates() {

        transactionService.income(TransactionCategory.SALARY, LocalDate.of(2026,12,1),
                new BigDecimal("500.00"), "Test income", account.getId());
        transactionService.income(TransactionCategory.SALARY, LocalDate.of(2026,12,16),
                new BigDecimal("450.00"), "Test income", account.getId());

        total = reportService.getTotalIncome(account.getCurrency(), LocalDate.of(2026,12,1), LocalDate.of(2026,12,16), account.getId());

        assertEquals(new BigDecimal("950.00"), total);
    }

    @Test
    void shouldCalculateTotalExpenses() {

        recordExpense(account, "200.00");
        recordExpense(account, "150.00");

        transactionService.expense(TransactionCategory.GROCERIES, LocalDate.now().minusDays(1),
                new BigDecimal("50.00"), "Test expense", account.getId());


        total = reportService.getTotalExpenses(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1), account.getId());

        assertEquals(new BigDecimal("350.00"), total);
    }

    @Test
    void shouldCalculateValidNetCashFlow() {

        //positive net cash flow
        recordIncome(account, "1000.00");
        recordExpense(account, "200.00");

        total = reportService.getNetCashFlow(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1), account.getId());

        assertEquals(new BigDecimal("800.00"), total);

        //zero net cash flow
        recordExpense(account, "800.00");

        total = reportService.getNetCashFlow(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1), account.getId());

        assertEquals(new BigDecimal("0.00"), total);

        //negative net cash flow
        recordExpense(account, "150.00");
        total = reportService.getNetCashFlow(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1), account.getId());

        assertEquals(new BigDecimal("-150.00"), total);
    }

    @Test
    void shouldRejectInvalidDateRange() {

        recordIncome(account, "1000.00");

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalIncome(account.getCurrency(), LocalDate.now(),
                        LocalDate.now().minusDays(1), account.getId()));
    }

    @Test
    void shouldReturnZeroForEmptyHistoryOrNoMatchingTransactions() {

        total = reportService.getTotalExpenses(account.getCurrency(), LocalDate.now(), LocalDate.now().plusDays(1), account.getId());

        assertEquals(new BigDecimal("0.00"), total.setScale(2, RoundingMode.UNNECESSARY));
    }

    @Test
    void shouldRejectNullReportParameters() {

        recordIncome(account, "1000.00");

        assertThrows(IllegalArgumentException.class, () ->
                reportService.getTotalExpenses(null, LocalDate.now(), LocalDate.now().plusDays(1), account.getId()));
    }

}