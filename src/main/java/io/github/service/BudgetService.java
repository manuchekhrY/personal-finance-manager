package io.github.service;

import io.github.enums.Currency;
import io.github.enums.TransactionCategory;
import io.github.model.Budget;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BudgetService {

    private final List<Budget> budgets;

    private int nextBudgetId = 1;

    public BudgetService() {
        this.budgets = new ArrayList<>();
    }

    public Budget createBudget(TransactionCategory category,
            Currency currency, YearMonth yearMonth, BigDecimal limit) {

        boolean exists = budgets.stream().anyMatch(
                budget -> budget.getCategory() == (category)
                          && budget.getCurrency() == (currency)
                          && budget.getYearMonth().equals(yearMonth));

        if (exists) throw new IllegalArgumentException("Budget already exists");

        Budget budget = new Budget(nextBudgetId, category, currency, yearMonth, limit);

        budgets.add(budget);

        nextBudgetId++;

        return budget;
    }

    public Optional<Budget> getBudgetById(int budgetId) {

        return budgets.stream()
                .filter(budget -> budget.getId() == budgetId)
                .findFirst();
    }

    public List<Budget> getAllBudgets() {
        return List.copyOf(budgets);
    }

    public List<Budget> getBudgetsByMonth(YearMonth yearMonth) {

        if (yearMonth == null) {
            throw new IllegalArgumentException("YearMonth cannot be null");
        }

        return budgets.stream()
                        .filter(budget -> budget.getYearMonth().equals(yearMonth)).toList();
    }

    public void updateBudgetLimit(int budgetId, BigDecimal newLimit) {

        Budget budget = getBudgetById(budgetId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Budget id " + budgetId + " not found"
                ));

        budget.updateLimit(newLimit);
    }

    public boolean deleteBudget(int budgetId) {
        return budgets.removeIf(budget -> budget.getId() == budgetId);
    }

}
