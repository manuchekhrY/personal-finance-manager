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

        validateBudgetParameters(currency, yearMonth,  limit);

        boolean exists = budgets.stream().anyMatch(
                budget -> budget.getCategory().equals(category)
                          && budget.getCurrency().equals(currency)
                          && budget.getYearMonth().equals(yearMonth));

        if (exists) throw new IllegalArgumentException("Budget already exists");

        Budget budget = new Budget(nextBudgetId, category, currency, yearMonth, limit);

        budgets.add(budget);

        nextBudgetId++;

        return budget;
    }

    public Optional<Budget> getBudgetById(int budgetId) {

        for(Budget budget : budgets) {
            if(budget.getId() == budgetId) return Optional.of(budget);
        }
        return Optional.empty();
    }

    public List<Budget> getAllBudgets() {
        return List.copyOf(budgets);
    }

    public List<Budget> getBudgetsByMonth(YearMonth yearMonth) {

        if(yearMonth == null) throw new IllegalArgumentException("yearMonth can't be null");

        List<Budget> budgetList = new ArrayList<>();

        for (Budget budget : budgets) {
            if (budget.getYearMonth().equals(yearMonth)) {
                budgetList.add(budget);
            }
        }

        return budgetList;
    }

    public void updateBudgetLimit(int budgetId, BigDecimal newLimit) {

        for (Budget budget : budgets) {
            if (budget.getId() == budgetId) {
                budget.updateLimit(newLimit);
                return;
            }
        }
        throw new IllegalArgumentException("Budget id " + budgetId + " not found");
    }

    public boolean deleteBudget(int budgetId) {

        Budget budget = budgets.stream().filter(b -> b.getId() == budgetId).findFirst().orElseThrow();

        return budgets.remove(budget);
    }

    private void validateBudgetParameters(Currency currency, YearMonth yearMonth, BigDecimal limit) {
        if(yearMonth == null || limit == null || currency == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid parameters");
        }
    }
}
