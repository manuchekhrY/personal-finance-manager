package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private static AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        accountService.createAccount("User", new BigDecimal("11.00"),
                AccountType.BANK, Currency.PLN);
    }

    @Test
    void checkStoredAccounts() {
        assertEquals(1, accountService.getAllAccounts().size());
        assertNotNull(accountService.getAccountById(1));
    }

    @Test
    void shouldHaveUniqueIDs() {

        accountService.createAccount("User2", new BigDecimal("100.00"),
                AccountType.BANK, Currency.PLN);
        accountService.createAccount("User3", new BigDecimal("10.00"),
                AccountType.BANK, Currency.USD);

        assertEquals(3, accountService.getAllAccounts().size());
        assertEquals(2, accountService.getAllAccounts().get(1).getId());
        assertEquals(3, accountService.getAllAccounts().get(2).getId());
    }

    @Test
    void shouldRejectRetrieveNotExistingAccount() {
        assertEquals(Optional.empty(), accountService.getAccountById(2));
    }

    @Test
    void shouldAllowRetrieveFromEmptyAccount() {
        AccountService newService = new AccountService();
        assertEquals(0, newService.getAllAccounts().size());
    }

    @Test
    void shouldNotStoreInvalidAccount() {
        assertThrows(IllegalArgumentException.class, () -> {
            accountService.createAccount("", new BigDecimal("100.00"),
                    AccountType.BANK, Currency.PLN);
        });
        assertEquals(1, accountService.getAllAccounts().size());
    }
}