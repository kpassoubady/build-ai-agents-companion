package com.example.expensetracker;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
     * Returns the expenses dated in the given month, ordered by date ascending.
     * Expenses on the same date keep the order they were added.
     */
    public List<Expense> listByMonth(YearMonth month) {
        Objects.requireNonNull(month, "month");
        return repository.findAll().stream()
                .filter(expense -> YearMonth.from(expense.date()).equals(month))
                .sorted(Comparator.comparing(Expense::date))
                .toList();
    }

    /** Sums amounts per category for the given month only. */
    public Map<Category, BigDecimal> totalByCategory(YearMonth month) {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense expense : listByMonth(month)) {
            totals.merge(expense.category(), expense.amount(), BigDecimal::add);
        }
        return totals;
    }
}
