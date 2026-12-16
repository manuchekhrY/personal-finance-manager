package io.github.model;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    private final AccountService accountService = new AccountService();
    private Account account;

    @BeforeEach
    void setUp() {
        account = accountService.createAccount("User", new BigDecimal("100.00"),
                AccountType.BANK, Currency.PLN);
    }

    //account creation tests
    @Test
    void createAccount() {

        assertNotNull(account);
        assertEquals(new BigDecimal("100.00"),
                account.getBalance());
    }

    @Test
    void acceptZeroBalance() {

        assertDoesNotThrow(() -> {
            account = accountService.createAccount("User",
                    new BigDecimal("0"), AccountType.BANK, Currency.PLN);
        });
    }

    @Test
    void shouldRejectNegativeBalance() {

        assertThrows(IllegalArgumentException.class, () -> {

            account = accountService.createAccount("User", new BigDecimal("-10.00"),
                    AccountType.CASH, Currency.USD);
        });
    }

    @Test
    void shouldRejectInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {

            account = accountService.createAccount("", new BigDecimal("10"),
                    AccountType.CASH, Currency.USD);
        });

    }

    @Test
    void shouldRejectNullCurrency() {
        assertThrows(NullPointerException.class, () -> {
            account = accountService.createAccount("User", new BigDecimal("1.00"),
                    AccountType.CASH, null);
        });
    }

    @Test
    void shouldRejectNullType() {
        assertThrows(NullPointerException.class, () -> {

            account = accountService.createAccount("User", new BigDecimal("1.00"),
                    null, Currency.EUR);
        });
    }

    @Test
    void shouldRejectNullBalance() {

        assertThrows(NullPointerException.class, () -> {

            account = accountService.createAccount("User", null,
                    AccountType.CASH, Currency.USD);
        });
    }

    @Test
    void shouldRejectExcessiveMonetaryPrecision() {
        assertThrows(ArithmeticException.class, () -> {
            account = accountService.createAccount("User", new BigDecimal("10.011"),
                    AccountType.CASH, Currency.USD);
        });
    }

    //deposit tests
    @Test
    void allowValidDeposit() {
        assertDoesNotThrow(() -> account.deposit(new BigDecimal("100.00")));

        assertDoesNotThrow(() -> account.deposit(new BigDecimal("200")));
        assertDoesNotThrow(() -> account.deposit(new BigDecimal("301")));
        assertEquals(new BigDecimal("701.00"), account.getBalance());
    }

    @Test
    void shouldRejectZeroDeposit() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("0")));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldRejectNegativeDeposit() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-10.00")));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldRejectNullDeposit() {
        assertThrows(NullPointerException.class, () -> account.deposit(null));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldRejectExcessiveAmount() {
        assertThrows(ArithmeticException.class, () -> account.deposit(new BigDecimal("100.001")));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldAcceptMinimumAmount() {
        assertDoesNotThrow(() -> account.deposit(new BigDecimal("100.01")));
        assertEquals(new BigDecimal("200.01"), account.getBalance());
    }

    //withdrawal tests
    @Test
    void shouldAllowValidWithdrawal() {
        assertDoesNotThrow(() -> account.withdraw(new BigDecimal("50.00")));
        assertEquals(new BigDecimal("50.00"), account.getBalance());

        assertDoesNotThrow(() -> account.withdraw(new BigDecimal("50.00")));
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void shouldRejectUnavailableWithdrawal() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("101.00")));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldRejectZeroWithdrawal() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("0.00")));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldRejectNegativeWithdrawal() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-10.00")));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    @Test
    void shouldRejectNullWithdrawal() {
        assertThrows(NullPointerException.class, () -> account.withdraw(null));
    }

    @Test
    void shouldRejectExcessiveWithdrawal() {
        assertThrows(ArithmeticException.class, () -> account.withdraw(new BigDecimal("10.001")));
        assertEquals(new BigDecimal("100.00"), account.getBalance());
    }

    //rename tests
    @Test
    void allowRenameAccount() {
        assertDoesNotThrow(() -> account.rename("New User"));
        assertEquals("New User", account.getName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "", "\t"})
    void shouldRejectEmptyAndBlankRename(String newName) {
        assertThrows(IllegalArgumentException.class, () -> account.rename(newName));
        assertEquals("User", account.getName());
    }

    @Test
    void shouldRejectNullRename() {
        assertThrows(IllegalArgumentException.class, () -> account.rename(null));
        assertEquals("User", account.getName());
    }
}