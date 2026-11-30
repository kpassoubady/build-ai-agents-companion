package com.example.expensetracker;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public void add(Expense expense) {
        repository.save(expense);
    }

    public List<Expense> list() {
        return repository.findAll();
    }

    public Map<Category, BigDecimal> totalByCategory() {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense expense : repository.findAll()) {
            totals.merge(expense.category(), expense.amount(), BigDecimal::add);
        }
        return totals;
    }
}
