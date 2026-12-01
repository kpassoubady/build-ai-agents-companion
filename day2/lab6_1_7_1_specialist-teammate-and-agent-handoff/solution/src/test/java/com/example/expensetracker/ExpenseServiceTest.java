package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExpenseServiceTest {

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    private static Expense expense(String description, String amount, Category category, LocalDate date) {
        return new Expense(description, new BigDecimal(amount), category, date);
    }

    @Test
    void listReturnsExpensesInTheOrderTheyWereAdded() {
        Expense first = expense("Groceries", "54.20", Category.FOOD, LocalDate.of(2026, 3, 2));
        Expense second = expense("Train ticket", "18.00", Category.TRANSPORT, LocalDate.of(2026, 3, 1));
        service.add(first);
        service.add(second);
        assertEquals(List.of(first, second), service.list());
    }

    @Test
    void totalByCategorySumsAmountsPerCategory() {
        service.add(expense("Groceries", "54.20", Category.FOOD, LocalDate.of(2026, 3, 2)));
        service.add(expense("Lunch", "12.50", Category.FOOD, LocalDate.of(2026, 3, 9)));
        service.add(expense("Train ticket", "18.00", Category.TRANSPORT, LocalDate.of(2026, 3, 1)));

        Map<Category, BigDecimal> totals = service.totalByCategory();

        assertEquals(new BigDecimal("66.70"), totals.get(Category.FOOD));
        assertEquals(new BigDecimal("18.00"), totals.get(Category.TRANSPORT));
    }

    @Test
    void totalByCategoryIsEmptyWhenNothingWasAdded() {
        assertTrue(service.totalByCategory().isEmpty());
    }
}
