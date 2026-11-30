package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ExpenseTest {

    @Test
    void keepsTheValuesItWasCreatedWith() {
        Expense expense = new Expense("Lunch", new BigDecimal("12.50"), Category.FOOD, LocalDate.of(2026, 3, 4));
        assertEquals("Lunch", expense.description());
        assertEquals(new BigDecimal("12.50"), expense.amount());
    }
}
