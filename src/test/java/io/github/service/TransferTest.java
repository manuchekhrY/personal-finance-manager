package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.enums.TransactionType;
import io.github.model.Account;
import io.github.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {

    private AccountService accountService;
    private TransactionService transactionService;

    private Account sourceAccount;
    private Account destinationAccount;

    private BigDecimal sourceBalanceBefore;
    private BigDecimal destinationBalanceBefore;
    private List<Transaction> historyBefore;


    @BeforeEach
    public void setUp() {
        accountService = new AccountService();
        transactionService = new TransactionService(accountService);

        sourceAccount = accountService.createAccount("User", new BigDecimal("1100.00"),
                AccountType.BANK, Currency.PLN);

        destinationAccount = accountService.createAccount("User2", new BigDecimal("500.00"),
                AccountType.CASH, Currency.PLN);

        sourceBalanceBefore = sourceAccount.getBalance();
        destinationBalanceBefore = destinationAccount.getBalance();

        historyBefore = transactionService.getAllTransactions();
    }

    private int recordTransfer(Account fromAccount, Account toAccount, String amount) {
        return transactionService.transfer(fromAccount.getId(), toAccount.getId(),
                new BigDecimal(amount), LocalDate.now(), "nothing");
    }

    @Test
    public void shouldTransferMoneyBetweenAccounts() {

        recordTransfer(sourceAccount, destinationAccount, "1100");

        assertEquals(new BigDecimal("0.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("1600.00"), destinationAccount.getBalance());

        assertEquals(TransactionType.TRANSFER_OUT, transactionService.getTransactionById(1).get().getType());
        assertEquals(TransactionType.TRANSFER_IN, transactionService.getTransactionById(2).get().getType());
        assertEquals(Currency.PLN, transactionService.getTransactionById(1).get().getCurrency());
    }

    @Test
    void shouldRetrieveTransferById() {

        recordTransfer(sourceAccount, destinationAccount, "100");
        recordTransfer(destinationAccount, sourceAccount, "400");

        transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                new BigDecimal("1000"), "salary", destinationAccount.getId());

        assertEquals(1, transactionService.getTransactionById(1).get().getTransferId());
        assertEquals(2, transactionService.getTransactionById(3).get().getTransferId());
        assertEquals(5, transactionService.getAllTransactions().size());

        assertEquals(new BigDecimal("100.00"), transactionService.getTransactionById(1).get().getAmount());
        assertEquals(TransactionType.TRANSFER_IN, transactionService.getTransactionById(4).get().getType());
    }

    @Test
    void shouldGenerateUniqueTransactionAndTransferIds() {

        int id = recordTransfer(sourceAccount, destinationAccount, "100");
        int id2 = recordTransfer(destinationAccount, sourceAccount, "400");

        List<Transaction> transactions = transactionService.getAllTransactions();

        long uniqueIds = transactions.stream()
                .map(Transaction::getId)
                .distinct()
                .count();

        assertNotEquals(id, id2);

        assertEquals(4, uniqueIds);

        assertEquals(4, transactions.size());
    }

    @Test
    void shouldRecordTransferInBothAccountHistories() {

        recordTransfer(sourceAccount, destinationAccount, "100");

        assertEquals(transactionService.getTransactionOfAccount(sourceAccount.getId()).getFirst(),
                transactionService.getTransactionsByTransferId(1).getFirst());
        assertEquals(transactionService.getTransactionOfAccount(destinationAccount.getId()).getFirst(),
                transactionService.getTransactionsByTransferId(1).get(1));
    }

    @Test
    void shouldGenerateUniqueIdForAllTransactionTypes() {

        transactionService.expense(TransactionCategory.OTHER_EXPENSE, LocalDate.now(),
                new BigDecimal("300"), "shopping", sourceAccount.getId());
        transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                new BigDecimal("1000"), "salary", destinationAccount.getId());

        recordTransfer(sourceAccount, destinationAccount, "100");

        List<Transaction> transactions = transactionService.getAllTransactions();

        long uniqueIds = transactions.stream()
                .map(Transaction::getId)
                .distinct()
                .count();

        assertEquals(4, uniqueIds);

        assertEquals(new BigDecimal("700.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("1600.00"), destinationAccount.getBalance());

        assertEquals(transactionService.getTransactionOfAccount(sourceAccount.getId()).getLast(),
                transactionService.getTransactionsByTransferId(1).getFirst());
    }

    @Test
    void shouldReturnEmptyForNonExistingTransfer() {

        recordTransfer(sourceAccount, destinationAccount, "100");
        recordTransfer(destinationAccount, sourceAccount, "400");

        transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                new BigDecimal("1000"), "salary", destinationAccount.getId());

        assertEquals(5, transactionService.getAllTransactions().size());
        assertTrue(transactionService.getTransactionsByTransferId(3).isEmpty());
    }

    //rejected transfer tests
    @Test
    void shouldRejectInsufficientFunds() {

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(sourceAccount, destinationAccount, "1101"));

        assertEquals(sourceBalanceBefore,  sourceAccount.getBalance());
        assertEquals(destinationBalanceBefore,  destinationAccount.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());
    }

    @Test
    void shouldRejectTransferToSameAccount() {

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(sourceAccount, sourceAccount, "100"));

        assertEquals(sourceBalanceBefore,  sourceAccount.getBalance());
        assertEquals(destinationBalanceBefore,  destinationAccount.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());
    }

    @Test
    void shouldRejectTransferBetweenDifferentCurrencies() {

        Account thirdAccount = accountService.createAccount("User3", new BigDecimal("500.00"),
                AccountType.CASH, Currency.EUR);

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(sourceAccount, thirdAccount, "100"));

        assertEquals(sourceBalanceBefore,  sourceAccount.getBalance());
        assertEquals(new BigDecimal("500.00"), thirdAccount.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());
    }

    @Test
    void shouldRejectTransferWithNonExistingAccount() {

        assertThrows(IllegalArgumentException.class, () ->
                transactionService.transfer(101, destinationAccount.getId(),
                        new BigDecimal("100"), LocalDate.now(), "nothing"));

        assertThrows(IllegalArgumentException.class, () ->
                transactionService.transfer(sourceAccount.getId(), 111,
                        new BigDecimal("100"), LocalDate.now(), "nothing"));

        assertEquals(sourceBalanceBefore,  sourceAccount.getBalance());
        assertEquals(destinationBalanceBefore,  destinationAccount.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-100", "-0.01"})
    void shouldRejectNonPositiveAmount(String amount) {

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(sourceAccount, destinationAccount, amount));

        assertEquals(sourceBalanceBefore,  sourceAccount.getBalance());
        assertEquals(destinationBalanceBefore,  destinationAccount.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());
    }

    @Test
    void shouldRejectAmountWithMoreThanTwoDecimalPlaces() {

        assertThrows(ArithmeticException.class, () ->
                recordTransfer(sourceAccount, destinationAccount, "0.001"));

        assertEquals(sourceBalanceBefore,  sourceAccount.getBalance());
        assertEquals(destinationBalanceBefore,  destinationAccount.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());
    }

    @Test
    void shouldRejectFutureDate() {

        assertThrows(IllegalArgumentException.class, () ->
                transactionService.transfer(sourceAccount.getId(), destinationAccount.getId(),
                        new BigDecimal("100"), LocalDate.now().plusDays(1), "nothing"));

        assertEquals(sourceBalanceBefore,  sourceAccount.getBalance());
        assertEquals(destinationBalanceBefore,  destinationAccount.getBalance());
        assertEquals(historyBefore, transactionService.getAllTransactions());
    }
}
