package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExpenseServiceMonthTest {

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    private static Expense expense(String description, String amount, Category category, LocalDate date) {
        return new Expense(description, new BigDecimal(amount), category, date);
    }

    @Test
    void sumsOnlyTheRequestedMonth() {
        service.add(expense("Groceries", "54.20", Category.FOOD, LocalDate.of(2026, 3, 2)));
        service.add(expense("Train ticket", "18.00", Category.TRANSPORT, LocalDate.of(2026, 3, 31)));
        service.add(expense("Rent", "900.00", Category.HOUSING, LocalDate.of(2026, 4, 1)));

        assertEquals(new BigDecimal("72.20"), service.totalForMonth(YearMonth.of(2026, 3)));
    }

    @Test
    void returnsZeroWhenMonthIsEmpty() {
        service.add(expense("Groceries", "54.20", Category.FOOD, LocalDate.of(2026, 3, 2)));

        assertEquals(BigDecimal.ZERO, service.totalForMonth(YearMonth.of(2026, 5)));
    }

    @Test
    void rejectsNullMonth() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> service.totalForMonth(null));
        assertEquals("month", thrown.getMessage());
    }
}
