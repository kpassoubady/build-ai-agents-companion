package com.example.expensetracker;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Application logic for recording and summarising expenses. */
public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public void add(Expense expense) {
        repository.save(expense);
    }

    /** Returns all expenses in the order they were added. */
    public List<Expense> list() {
        return repository.findAll();
    }

    /** Sums amounts per category. Categories with no expenses are absent from the map. */
    public Map<Category, BigDecimal> totalByCategory() {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense expense : repository.findAll()) {
            totals.merge(expense.category(), expense.amount(), BigDecimal::add);
        }
        return totals;
    }

    /**
     * Returns, for the month, each category whose spending is over its limit, mapped to spent minus limit.
     * Spending exactly at the limit is not over. Categories without a limit are ignored.
     */
    public Map<Category, BigDecimal> overBudget(YearMonth month, Map<Category, BigDecimal> limits) {
        Map<Category, BigDecimal> spent = new EnumMap<>(Category.class);
        for (Expense expense : repository.findAll()) {
            if (YearMonth.from(expense.date()).equals(month)) {
                spent.merge(expense.category(), expense.amount(), BigDecimal::add);
            }
        }
        Map<Category, BigDecimal> over = new EnumMap<>(Category.class);
        for (Map.Entry<Category, BigDecimal> entry : spent.entrySet()) {
            BigDecimal limit = limits.get(entry.getKey());
            if (limit != null && entry.getValue().compareTo(limit) > 0) {
                over.put(entry.getKey(), entry.getValue().subtract(limit));
            }
        }
        return over;
    }
}
