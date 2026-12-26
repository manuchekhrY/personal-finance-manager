package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.model.Account;
import io.github.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {

    private AccountService accountService;
    private TransactionService transactionService;

    private Account account;
    private Account secondAccount;
    private Transaction transaction;
    private BigDecimal originalBalance;
    private int originalHistorySize;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        transactionService = new TransactionService(accountService);

        account = accountService.createAccount("User", new BigDecimal("1100.00"),
                AccountType.BANK, Currency.PLN);

        secondAccount = accountService.createAccount("User2", new BigDecimal("900.00"),
                AccountType.CASH, Currency.USD);

        originalBalance = account.getBalance();
        originalHistorySize = transactionService
                .getAllTransactions()
                .size();
    }

    @Test
    void shouldAcceptValidTransactionIncome() {

        assertDoesNotThrow(() -> {
            transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                    new BigDecimal("1500"), null, account.getId());
        });

        assertEquals(new BigDecimal("2600.00"), account.getBalance());
        assertEquals(1, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldAcceptValidTransactionExpense() {

        transactionService.expense(TransactionCategory.OTHER_EXPENSE, LocalDate.now(),
                    new BigDecimal("500"), null, account.getId());

        assertEquals(new BigDecimal("600.00"), account.getBalance());
        assertEquals(1, transactionService.getAllTransactions().size());

        transactionService.expense(TransactionCategory.TRANSPORT, LocalDate.now(),
                    new BigDecimal("600"), null, account.getId());

        assertEquals(new BigDecimal("0.00"), account.getBalance());
        assertEquals(2, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldRecordTransactionOfDifferentAccount() {

        transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                    new BigDecimal("600"), "SALARY", account.getId());

        transaction = transactionService.expense(TransactionCategory.TRANSPORT, LocalDate.now(),
                    new BigDecimal("600"), "expense", secondAccount.getId());

        assertEquals(new BigDecimal("1700.00"), account.getBalance());
        assertEquals(new BigDecimal("300.00"), secondAccount.getBalance());
        assertEquals(Currency.USD, transaction.getCurrency());
        assertEquals(2, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldRejectUnavailableExpenseAmount() {

        assertThrows(IllegalArgumentException.class, () -> transactionService.expense(TransactionCategory.OTHER_EXPENSE, LocalDate.now(),
                new BigDecimal("1200"), "SALARY", account.getId()));

        assertEquals(originalBalance, account.getBalance());
        assertEquals(originalHistorySize, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldRejectNonExistingAccount() {

        assertThrows(IllegalArgumentException.class, () -> transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                new BigDecimal("600"), "SALARY", (accountService.getAllAccounts().size())+1));

        assertEquals(originalHistorySize, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldRejectExcessiveAmount() {

        assertThrows(ArithmeticException.class, () -> transactionService.expense(TransactionCategory.TRANSPORT,
                LocalDate.now().minusDays(1),
                new BigDecimal("0.001"), "", account.getId()));

        assertEquals(originalBalance, account.getBalance());
        assertEquals(originalHistorySize, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldRejectIncompatibleCategory() {

        assertThrows(IllegalArgumentException.class, () -> transactionService.income(TransactionCategory.GROCERIES, LocalDate.now(),
                new BigDecimal("1500"), "Got salary.", account.getId()));

        assertEquals(originalBalance, account.getBalance());
        assertEquals(originalHistorySize, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldRejectFutureDate() {

        assertThrows(IllegalArgumentException.class, () -> transactionService.income(TransactionCategory.SALARY, LocalDate.now().plusDays(1),
                new BigDecimal("1500"), "Got salary.", account.getId()));

        assertEquals(originalBalance, account.getBalance());
        assertEquals(originalHistorySize, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldAllowRetrieveTransaction() {

        transaction = transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                    new BigDecimal("600"), "SALARY", account.getId());

        Transaction transaction1 = transactionService.income(TransactionCategory.OTHER_INCOME, LocalDate.now(),
                    new BigDecimal("100"), "SALARY", account.getId());

        assertThrows(UnsupportedOperationException.class, () -> transactionService.getAllTransactions().clear());

        assertEquals(new BigDecimal("1800.00"), account.getBalance());
        assertEquals(2, transactionService.getAllTransactions().size());
        assertEquals(transaction, transactionService.getTransactionById(transaction.getId()).get());
        assertEquals(transaction1, transactionService.getTransactionById(transaction1.getId()).get());

        assertEquals(1, transaction.getId());
        assertEquals(2, transaction1.getId());

        assertEquals(2, transactionService.getTransactionOfAccount(account.getId()).size());

        assertEquals(originalHistorySize, transactionService.getTransactionOfAccount(secondAccount.getId()).size());

        assertEquals(Optional.empty(), transactionService.getTransactionById(3));
    }



}