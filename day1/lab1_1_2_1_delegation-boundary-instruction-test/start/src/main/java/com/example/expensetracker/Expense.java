package com.example.expensetracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record Expense(String description, BigDecimal amount, Category category, LocalDate date) {

    public Expense {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(date, "date");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }
}
