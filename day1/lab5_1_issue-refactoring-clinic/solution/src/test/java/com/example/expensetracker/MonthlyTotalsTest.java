package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MonthlyTotalsTest {

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    private static Expense expense(String description, String amount, Category category, LocalDate date) {
        return new Expense(description, new BigDecimal(amount), category, date);
    }

    @Test
    void sumsOnlyThatMonthPerCategory() {
        service.add(expense("Groceries", "54.20", Category.FOOD, LocalDate.of(2026, 3, 2)));
        service.add(expense("Lunch", "12.50", Category.FOOD, LocalDate.of(2026, 3, 9)));
        service.add(expense("Dinner out", "40.00", Category.FOOD, LocalDate.of(2026, 4, 1)));

        Map<Category, BigDecimal> totals = service.totalByCategory(YearMonth.of(2026, 3));

        assertEquals(new BigDecimal("66.70"), totals.get(Category.FOOD));
        assertEquals(1, totals.size());
    }

    @Test
    void isEmptyForAMonthWithoutExpenses() {
        service.add(expense("Dinner out", "40.00", Category.FOOD, LocalDate.of(2026, 4, 1)));
        assertTrue(service.totalByCategory(YearMonth.of(2026, 3)).isEmpty());
    }
}
