package io.github.service;

import io.github.dto.AccountDTO;
import io.github.util.AccountValidator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountService {

    private final Map<Integer ,AccountDTO> accounts;
    private BigDecimal operationResult;

    public AccountService() {
        accounts = new HashMap<>();
    }

    private boolean createAccount(AccountDTO accountDTO) {

        accounts.put(accountDTO.getId(), accountDTO);

        return true;
    }

    private void depositAccount(AccountDTO accountDTO, BigDecimal amount) {
        operationResult = accountDTO.getBalance().add(amount);

        AccountValidator.positiveOperation(operationResult.intValue());

        accountDTO.setBalance(operationResult);
    }

    private void withdrawAccount(AccountDTO accountDTO, BigDecimal amount) {
        operationResult = accountDTO.getBalance().subtract(amount);

        AccountValidator.positiveOperation(operationResult.intValue());

        accountDTO.setBalance(operationResult);
    }

    private void renameAccount(AccountDTO accountDTO, String newName) {
        AccountValidator.validateAccountName(newName);
        accountDTO.setName(newName);
    }

    private List<AccountDTO> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    private AccountDTO getAccountById(int id) {
        return accounts.get(id);
    }

}
