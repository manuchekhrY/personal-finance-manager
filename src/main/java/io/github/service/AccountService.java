package io.github.service;

import io.github.dto.AccountDTO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountService {

    private final Map<Integer ,AccountDTO> accounts;

    public AccountService() {
        accounts = new HashMap<>();
    }

    private boolean createAccount(AccountDTO accountDTO) {

        accounts.put(accountDTO.getId(), accountDTO);

        return true;
    }

    private void depositAccount(AccountDTO accountDTO, BigDecimal amount) {
        accountDTO.setBalance(accountDTO.getBalance().add(amount));
    }

    private void withdrawAccount(AccountDTO accountDTO, BigDecimal amount) {
        accountDTO.setBalance(accountDTO.getBalance().subtract(amount));
    }

    private void renameAccount(AccountDTO accountDTO, String newName) {
        accountDTO.setName(newName);
    }

    private List<AccountDTO> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    private AccountDTO getAccountById(int id) {
        return accounts.get(id);
    }

}
