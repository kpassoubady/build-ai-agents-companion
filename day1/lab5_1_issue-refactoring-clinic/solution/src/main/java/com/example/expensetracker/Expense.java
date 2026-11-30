package com.example.expensetracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** One recorded expense. */
public record Expense(String description, BigDecimal amount, Category category, LocalDate date) {

    public Expense {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(date, "date");
    }
}
