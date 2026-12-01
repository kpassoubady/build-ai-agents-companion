package com.example.expensetracker;

import java.util.List;

/** Storage abstraction for expenses. */
public interface ExpenseRepository {

    void save(Expense expense);

    /** Returns all saved expenses in the order they were saved. */
    List<Expense> findAll();
}
