package io.github.service;

import io.github.enums.AccountType;
import io.github.enums.Currency;
import io.github.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService();
        accountService.createAccount("User", new BigDecimal("11.00"),
                AccountType.BANK, Currency.PLN);
    }

    @Test
    void checkStoredAccounts() {
        assertEquals(1, accountService.getAllAccounts().size());
        assertEquals(
                1,
                accountService.getAccountById(1)
                        .orElseThrow()
                        .getId()
        );
    }

    @Test
    void shouldReturnAllCreatedAccounts() {
        Account secondAccount = accountService.createAccount("User", new BigDecimal("113.00"),
                AccountType.CASH, Currency.USD);
        Account thirdAccount = accountService.createAccount("User", new BigDecimal("511.00"),
                AccountType.SAVINGS, Currency.EUR);

        assertTrue(accountService.getAllAccounts().contains(secondAccount));
        assertTrue(accountService.getAllAccounts().contains(thirdAccount));
        assertEquals(3, accountService.getAllAccounts().size());
    }

    @Test
    void shouldProtectInternalAccountCollection() {

        List<Account> retrievedAccounts = accountService.getAllAccounts();

        retrievedAccounts.clear();

        assertTrue(retrievedAccounts.isEmpty());
        assertEquals(1, accountService.getAllAccounts().size());
        assertTrue(accountService.getAccountById(1).isPresent());
    }

    @Test
    void shouldHaveUniqueIDs() {

        accountService.createAccount("User2", new BigDecimal("100.00"),
                AccountType.BANK, Currency.PLN);
        accountService.createAccount("User3", new BigDecimal("10.00"),
                AccountType.BANK, Currency.USD);

        long uniqueIds = accountService.getAllAccounts().stream()
                .map(Account::getId)
                .distinct()
                .count();
        assertEquals(uniqueIds, accountService.getAllAccounts().size());
        assertEquals(3, accountService.getAllAccounts().size());
        assertEquals(3, uniqueIds);//dont forget to add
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