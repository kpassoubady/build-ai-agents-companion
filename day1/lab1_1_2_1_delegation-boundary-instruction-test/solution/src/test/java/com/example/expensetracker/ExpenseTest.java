package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ExpenseTest {

    private static final LocalDate DAY = LocalDate.of(2026, 3, 1);

    @Test
    void createsExpenseWithValidValues() {
        Expense expense = new Expense("Lunch", new BigDecimal("12.50"), Category.FOOD, DAY);
        assertEquals("Lunch", expense.description());
        assertEquals(Category.FOOD, expense.category());
    }

    @Test
    void rejectsZeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Expense("Free", BigDecimal.ZERO, Category.OTHER, DAY));
    }
}
