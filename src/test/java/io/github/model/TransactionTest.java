package io.github.model;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.service.AccountService;
import io.github.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    private AccountService accountService;
    private TransactionService transactionService;

    private Account account;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        transactionService = new TransactionService(accountService);

        account = accountService.createAccount("User", new BigDecimal("1100.00"),
                AccountType.BANK, Currency.PLN);
    }

    @Test
    void validateTransaction() {
        assertDoesNotThrow(() -> {
            transaction = transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                    new BigDecimal("1500"), null, account.getId());
        });
        assertEquals(new BigDecimal("1500.00"), transaction.getAmount());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-10", "-0.01"})
    void shouldRejectNonPositiveAmount(String amount) {

        assertThrows(IllegalArgumentException.class, () ->
                transaction = transactionService.expense(TransactionCategory.TRANSPORT,
                LocalDate.now().minusDays(1),
                new BigDecimal(amount), "", account.getId()));
    }

    @Test
    void shouldRejectExcessiveAmount() {

        assertThrows(ArithmeticException.class, () -> transactionService.expense(TransactionCategory.TRANSPORT,
                LocalDate.now().minusDays(1),
                new BigDecimal("0.001"), "", account.getId()));
    }

    @Test
    void shouldRejectInvalidCategory() {

        assertThrows(IllegalArgumentException.class, () -> transactionService.income(TransactionCategory.GROCERIES, LocalDate.now(),
                new BigDecimal("1500"), "Got salary.", account.getId()));
        assertThrows(IllegalArgumentException.class, () -> transactionService.expense(TransactionCategory.SALARY, LocalDate.now(),
                new BigDecimal("1500"), "Got salary.", account.getId()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "1", "10"})
    void shouldAcceptValidDate(int day) {

        assertDoesNotThrow(() -> {
            transactionService.income(TransactionCategory.SALARY, LocalDate.now().minusDays(day),
                    new BigDecimal("1500"), "Got salary.", account.getId());
        });
    }

    @Test
    void shouldRejectFutureDate() {

        assertThrows(IllegalArgumentException.class, () -> transactionService.income(TransactionCategory.SALARY, LocalDate.now().plusDays(1),
                new BigDecimal("1500"), "Got salary.", account.getId()));
    }

    @Test
    void shouldRejectNullAttributes() {

        assertThrows(NullPointerException.class, () -> transactionService.income(null, null,
                new BigDecimal("1500"), "Got salary.", account.getId()));
    }

}