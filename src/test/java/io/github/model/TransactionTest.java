package io.github.model;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    private Account account;
    private Transaction transaction;

    @BeforeEach
    void setUp() {

        account = new Account(1, "User", AccountType.BANK,
                Currency.PLN, new BigDecimal("1100.00"));
    }

    @Test
    void validateTransaction() {
        assertDoesNotThrow(() -> {
            transaction = new Transaction(1, TransactionType.INCOME, TransactionCategory.SALARY,
                    LocalDate.now(), new BigDecimal("1500"), null, account.getId(), Currency.EUR);
        });
        assertEquals(new BigDecimal("1500.00"), transaction.getAmount());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-10", "-0.01"})
    void shouldRejectNonPositiveAmount(String amount) {

        assertThrows(IllegalArgumentException.class, () ->
                transaction = new Transaction(1, TransactionType.INCOME, TransactionCategory.SALARY,
                        LocalDate.now(), new BigDecimal(amount), null, account.getId(), Currency.EUR));
    }

    @Test
    void shouldRejectExcessiveAmount() {

        assertThrows(ArithmeticException.class, () ->
                transaction = new Transaction(1, TransactionType.INCOME, TransactionCategory.SALARY,
                        LocalDate.now(), new BigDecimal("0.001"), null, account.getId(), Currency.EUR));
    }

    @Test
    void shouldRejectInvalidCategory() {

        assertThrows(IllegalArgumentException.class, () ->
                transaction = new Transaction(1, TransactionType.INCOME, TransactionCategory.GROCERIES,
                        LocalDate.now(), new BigDecimal("1500"), null, account.getId(), Currency.EUR));

        assertThrows(IllegalArgumentException.class, () ->
                transaction = new Transaction(1, TransactionType.EXPENSE, TransactionCategory.SALARY,
                        LocalDate.now(), new BigDecimal("1500"), null, account.getId(), Currency.EUR));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 20})
    void shouldAcceptValidDate(int day) {

        assertDoesNotThrow(() -> {
            transaction = new Transaction(1, TransactionType.INCOME, TransactionCategory.SALARY,
                    LocalDate.now().minusDays(day), new BigDecimal("1500"), null, account.getId(), Currency.EUR);
        });

        assertEquals(LocalDate.now().minusDays(day), transaction.getDate());
    }

    @Test
    void shouldRejectFutureDate() {

        assertThrows(IllegalArgumentException.class, () ->
                transaction = new Transaction(1, TransactionType.INCOME, TransactionCategory.SALARY,
                        LocalDate.now().plusDays(1), new BigDecimal("1500"), null, account.getId(), Currency.EUR));
    }

    @Test
    void shouldRejectNullAttributes() {

        assertThrows(NullPointerException.class, () ->
                transaction = new Transaction(1, null, TransactionCategory.SALARY,
                LocalDate.now(), new BigDecimal("1500"), "Description", account.getId(), Currency.EUR));
    }

    @Test
    void shouldAcceptValidTransfer() {
        assertDoesNotThrow(() ->
                new Transaction(1, TransactionType.TRANSFER_OUT, TransactionCategory.TRANSFER_OUT,
                        LocalDate.now(), new BigDecimal("100"),
                        "Testing", account.getId(), Currency.EUR, 1));
    }

    @Test
    void shouldRejectTransferWithoutId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.TRANSFER_OUT, TransactionCategory.TRANSFER_OUT,
                        LocalDate.now(), new BigDecimal("100"),
                        "Testing", account.getId(), Currency.EUR));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectNonPositiveTransferId(int id) {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.TRANSFER_OUT, TransactionCategory.TRANSFER_OUT,
                        LocalDate.now(), new BigDecimal("100"),
                        "Testing", account.getId(), Currency.EUR, id));
    }

    @Test
    void shouldRejectIncompatibleTransferCategory() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.TRANSFER_OUT, TransactionCategory.TRANSFER_IN,
                        LocalDate.now(), new BigDecimal("100"),
                        "Testing", account.getId(), Currency.EUR, 1));
    }

    @Test
    void shouldRejectIncomeTypeWithTransfer() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.INCOME, TransactionCategory.SALARY,
                        LocalDate.now(), new BigDecimal("100"),
                        "Testing", account.getId(), Currency.EUR, 1));
    }

    @Test
    void shouldRejectExpenseTypeWithTransfer() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(1, TransactionType.EXPENSE, TransactionCategory.GROCERIES,
                        LocalDate.now(), new BigDecimal("100"),
                        "Testing", account.getId(), Currency.EUR, 1));
    }
}