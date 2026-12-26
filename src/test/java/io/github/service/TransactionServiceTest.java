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

    private Transaction recordIncome(Account target, String amount) {
        return transactionService.income(
                TransactionCategory.SALARY,
                LocalDate.now(),
                new BigDecimal(amount),
                "Test income",
                target.getId()
        );
    }

    @Test
    void shouldAcceptValidTransactionIncome() {

        assertDoesNotThrow(() -> recordIncome(account, "1500.00"));

        assertEquals(new BigDecimal("2600.00"), account.getBalance());
        assertEquals(1, transactionService.getAllTransactions().size());
        assertEquals(Currency.PLN, account.getCurrency());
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

        recordIncome(account, "600.00");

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
                new BigDecimal("1000"), "Got salary.", account.getId()));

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
    void shouldRetrieveTransactionById() {
        transaction = recordIncome(account, "600.00");

        assertEquals(new BigDecimal("1700.00"), account.getBalance());
        assertEquals(transaction, transactionService.getTransactionById(transaction.getId()).get());
    }

    @Test
    void shouldReturnEmptyForUnknownTransaction() {

        assertEquals(Optional.empty(), transactionService.getTransactionById(1));
    }

    @Test
    void shouldReturnAllTransactions() {
        transaction = recordIncome(account, "600.00");
        Transaction second = recordIncome(account, "100.00");

        assertEquals(2, transactionService.getAllTransactions().size());
        assertEquals(TransactionCategory.SALARY, transaction.getCategory());
        assertEquals(Currency.PLN, second.getCurrency());

    }

    @Test
    void shouldReturnOnlyTransactionsOfRequestedAccount() {
        recordIncome(account, "600.00");
        recordIncome(secondAccount, "500.00");

        assertEquals(2, transactionService.getAllTransactions().size());
        assertEquals(1, transactionService.getTransactionOfAccount(secondAccount.getId()).size());
        assertEquals(new BigDecimal("500.00"),
                transactionService.getTransactionOfAccount(secondAccount.getId()).get(0).getAmount());
    }

    @Test
    void shouldProtectTransactionHistory() {
        recordIncome(account, "600.00");
        recordIncome(account, "100.00");

        assertThrows(UnsupportedOperationException.class, () -> transactionService.getAllTransactions().clear());
        assertEquals(2, transactionService.getAllTransactions().size());
    }

    @Test
    void shouldGenerateUniqueTransactionIds() {
        transaction = recordIncome(account, "600.00");
        Transaction second = recordIncome(account, "100.00");

        assertEquals(1, transaction.getId());
        assertEquals(2, second.getId());
        assertEquals(2, transactionService.getAllTransactions().size());
    }
}