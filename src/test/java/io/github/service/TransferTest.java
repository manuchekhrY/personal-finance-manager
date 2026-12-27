package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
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

    private Account firstAccount;
    private Account secondAccount;
    private Account thirdAccount;

    private BigDecimal sourceBalanceBefore;
    private BigDecimal destinationBalanceBefore;
    private List<Transaction> historyBefore;


    @BeforeEach
    public void setUp() {
        accountService = new AccountService();
        transactionService = new TransactionService(accountService);

        firstAccount = accountService.createAccount("User", new BigDecimal("1100.00"),
                AccountType.BANK, Currency.PLN);

        secondAccount = accountService.createAccount("User2", new BigDecimal("500.00"),
                AccountType.CASH, Currency.PLN);

        sourceBalanceBefore = firstAccount.getBalance();
        destinationBalanceBefore = secondAccount.getBalance();

        historyBefore = transactionService.getAllTransactions();
    }

    private int recordTransfer(Account fromAccount, Account toAccount, String amount) {
        return transactionService.transfer(fromAccount.getId(), toAccount.getId(),
                new BigDecimal(amount), LocalDate.now(), "nothing");
    }

    @Test
    public void testTransfer() {

        assertDoesNotThrow(() -> recordTransfer(firstAccount, secondAccount, "1100"));

        assertEquals(new BigDecimal("0.00"), firstAccount.getBalance());
        assertEquals(new BigDecimal("1600.00"), secondAccount.getBalance());
    }

    @Test
    void shouldRetrieveTransferById() {

        recordTransfer(firstAccount, secondAccount, "100");

        assertEquals(2, transactionService.getTransactionsByTransferId(1).size());
    }

    @Test
    void shouldGenerateUniqueTransactionAndTransferIds() {

        int id = recordTransfer(firstAccount, secondAccount, "100");
        int id2 = recordTransfer(secondAccount, firstAccount, "400");

        List<Transaction> transactions = transactionService.getAllTransactions();

        assertEquals(4, transactions.size());
        assertEquals(1, transactions.get(0).getId());
        assertEquals(2, transactions.get(1).getId());

        assertEquals(id, transactions.get(0).getTransferId());
        assertEquals(id, transactions.get(1).getTransferId());

        assertEquals(id2, transactions.get(2).getTransferId());
        assertEquals(id2, transactions.get(3).getTransferId());
    }

    @Test
    void shouldProvideCorrectHistory() {

        recordTransfer(firstAccount, secondAccount, "100");

        assertEquals(transactionService.getTransactionOfAccount(firstAccount.getId()).getFirst(),
                transactionService.getTransactionsByTransferId(1).getFirst());
        assertEquals(transactionService.getTransactionOfAccount(secondAccount.getId()).getFirst(),
                transactionService.getTransactionsByTransferId(1).get(1));
    }

    @Test
    void shouldGenerateUniqueIdForAllTransactionTypes() {

        transactionService.expense(TransactionCategory.OTHER_EXPENSE, LocalDate.now(),
                new BigDecimal("300"), "shopping", firstAccount.getId());
        transactionService.income(TransactionCategory.SALARY, LocalDate.now(),
                new BigDecimal("1000"), "salary", secondAccount.getId());

        recordTransfer(firstAccount, secondAccount, "100");

        assertEquals(new BigDecimal("700.00"), firstAccount.getBalance());
        assertEquals(new BigDecimal("1600.00"), secondAccount.getBalance());

        assertEquals(1, transactionService.getTransactionOfAccount(firstAccount.getId()).get(0).getId());
        assertEquals(2, transactionService.getTransactionOfAccount(secondAccount.getId()).get(0).getId());

        assertEquals(3, transactionService.getTransactionOfAccount(firstAccount.getId()).get(1).getId());
        assertEquals(4, transactionService.getTransactionOfAccount(secondAccount.getId()).get(1).getId());

        assertEquals(transactionService.getTransactionOfAccount(firstAccount.getId()).getLast(),
                transactionService.getTransactionsByTransferId(1).getFirst());
    }

    @Test
    void shouldReturnEmptyForNonExistingTransfer() {

        assertEquals(0, transactionService.getTransactionsByTransferId(1).size());
    }

    //rejected transfer tests
    @Test
    void shouldRejectInsufficientFunds() {

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(firstAccount, secondAccount, "1101"));

        assertEquals(sourceBalanceBefore,  firstAccount.getBalance());
        assertEquals(destinationBalanceBefore,  secondAccount.getBalance());
        assertEquals(0, historyBefore.size());
    }

    @Test
    void shouldRejectTransferBetweenOneAccount() {

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(firstAccount, firstAccount, "100"));

        assertEquals(sourceBalanceBefore,  firstAccount.getBalance());
        assertEquals(destinationBalanceBefore,  secondAccount.getBalance());
        assertEquals(0, historyBefore.size());
    }

    @Test
    void shouldRejectMismatchingCurrency() {

        thirdAccount = accountService.createAccount("User3", new BigDecimal("500.00"),
                AccountType.CASH, Currency.EUR);

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(firstAccount, thirdAccount, "100"));

        assertEquals(sourceBalanceBefore,  firstAccount.getBalance());
        assertEquals(0, historyBefore.size());
    }

    @Test
    void shouldRejectTransferWithNonExistingAccount() {

        assertThrows(NullPointerException.class, () ->
                recordTransfer(thirdAccount, secondAccount, "100"));

        assertThrows(NullPointerException.class, () ->
                recordTransfer(firstAccount, thirdAccount, "100"));

        assertEquals(sourceBalanceBefore,  firstAccount.getBalance());
        assertEquals(destinationBalanceBefore,  secondAccount.getBalance());
        assertEquals(0, historyBefore.size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-100", "-0.01"})
    void shouldRejectNonPositiveAmount(String amount) {

        assertThrows(IllegalArgumentException.class, () ->
                recordTransfer(firstAccount, secondAccount, amount));

        assertEquals(sourceBalanceBefore,  firstAccount.getBalance());
        assertEquals(destinationBalanceBefore,  secondAccount.getBalance());
        assertEquals(0, historyBefore.size());
    }

    @Test
    void shouldRejectExcessiveAmount() {

        assertThrows(ArithmeticException.class, () ->
                recordTransfer(firstAccount, secondAccount, "0.001"));

        assertEquals(sourceBalanceBefore,  firstAccount.getBalance());
        assertEquals(destinationBalanceBefore,  secondAccount.getBalance());
        assertEquals(0, historyBefore.size());
    }

    @Test
    void shouldRejectFutureDate() {

        assertThrows(IllegalArgumentException.class, () ->
                transactionService.transfer(firstAccount.getId(), secondAccount.getId(),
                        new BigDecimal("100"), LocalDate.now().plusDays(1), "nothing"));

        assertEquals(sourceBalanceBefore,  firstAccount.getBalance());
        assertEquals(destinationBalanceBefore,  secondAccount.getBalance());
        assertEquals(0, historyBefore.size());
    }
}
