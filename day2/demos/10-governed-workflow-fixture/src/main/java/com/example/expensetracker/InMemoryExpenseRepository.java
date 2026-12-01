package com.example.expensetracker;

import java.util.ArrayList;
import java.util.List;

/** Keeps expenses in memory for the lifetime of the object. */
public class InMemoryExpenseRepository implements ExpenseRepository {

    private final List<Expense> expenses = new ArrayList<>();

    @Override
    public void save(Expense expense) {
        expenses.add(expense);
    }

    @Override
    public List<Expense> findAll() {
        return List.copyOf(expenses);
    }
}
