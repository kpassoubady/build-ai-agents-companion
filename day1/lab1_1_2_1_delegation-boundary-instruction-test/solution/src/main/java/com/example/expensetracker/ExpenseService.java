package com.example.expensetracker;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Application service for recording and summarizing expenses.
 *
 * <p>All storage goes through the {@link ExpenseRepository} supplied at construction.
 */
public class ExpenseService {

    private final ExpenseRepository repository;

    /**
     * Creates a service backed by the given repository.
     *
     * @param repository where expenses are stored and read from
     */
    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    /**
     * Records an expense.
     *
     * @param expense the expense to store
     */
    public void add(Expense expense) {
        repository.save(expense);
    }

    /**
     * Returns every recorded expense.
     *
     * @return an unmodifiable snapshot of all expenses
     */
    public List<Expense> list() {
        return repository.findAll();
    }

    /**
     * Sums expense amounts for each category that has at least one expense.
     *
     * @return the total amount per category; categories without expenses are absent
     */
    public Map<Category, BigDecimal> totalByCategory() {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense expense : repository.findAll()) {
            totals.merge(expense.category(), expense.amount(), BigDecimal::add);
        }
        return totals;
    }
}
