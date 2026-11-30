package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExpenseServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 30);

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    private static Expense expense(String description, String amount, Category category) {
        return new Expense(description, new BigDecimal(amount), category, DAY);
    }

    @Test
    void addReturnsTheSavedExpense() {
        Expense lunch = expense("Lunch", "12.50", Category.FOOD);

        assertEquals(lunch, service.add(lunch));
    }

    @Test
    void listReturnsExpensesInTheOrderTheyWereAdded() {
        Expense lunch = expense("Lunch", "12.50", Category.FOOD);
        Expense bus = expense("Bus pass", "40.00", Category.TRANSPORT);
        service.add(lunch);
        service.add(bus);

        assertEquals(List.of(lunch, bus), service.list());
    }

    @Test
    void totalByCategorySumsAmountsPerCategory() {
        service.add(expense("Lunch", "12.50", Category.FOOD));
        service.add(expense("Groceries", "30.25", Category.FOOD));
        service.add(expense("Bus pass", "40.00", Category.TRANSPORT));

        Map<Category, BigDecimal> totals = service.totalByCategory();

        assertEquals(new BigDecimal("42.75"), totals.get(Category.FOOD));
        assertEquals(new BigDecimal("40.00"), totals.get(Category.TRANSPORT));
        assertEquals(2, totals.size());
    }

    @Test
    void totalByCategoryIsEmptyWhenThereAreNoExpenses() {
        assertTrue(service.totalByCategory().isEmpty());
    }

    @Test
    void expenseRejectsAnAmountOfZeroOrLess() {
        assertThrows(IllegalArgumentException.class,
                () -> expense("Refund", "0", Category.OTHER));
        assertThrows(IllegalArgumentException.class,
                () -> expense("Refund", "-5.00", Category.OTHER));
    }

    @Test
    void listReturnsACopyThatCannotChangeTheStoredExpenses() {
        service.add(expense("Lunch", "12.50", Category.FOOD));

        assertThrows(UnsupportedOperationException.class, () -> service.list().clear());
    }
}
