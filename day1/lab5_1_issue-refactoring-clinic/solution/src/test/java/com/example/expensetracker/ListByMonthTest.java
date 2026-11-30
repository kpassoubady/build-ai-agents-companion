package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ListByMonthTest {

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    private static Expense expense(String description, String amount, Category category, LocalDate date) {
        return new Expense(description, new BigDecimal(amount), category, date);
    }

    @Test
    void returnsOnlyThatMonthSortedByDate() {
        Expense late = expense("Rent", "900.00", Category.HOUSING, LocalDate.of(2026, 3, 28));
        Expense early = expense("Train ticket", "18.00", Category.TRANSPORT, LocalDate.of(2026, 3, 1));
        Expense otherMonth = expense("Concert", "60.00", Category.ENTERTAINMENT, LocalDate.of(2026, 4, 2));
        service.add(late);
        service.add(otherMonth);
        service.add(early);

        assertEquals(List.of(early, late), service.listByMonth(YearMonth.of(2026, 3)));
    }

    @Test
    void keepsInsertionOrderForTheSameDate() {
        Expense first = expense("Coffee", "3.50", Category.FOOD, LocalDate.of(2026, 3, 5));
        Expense second = expense("Bus", "2.00", Category.TRANSPORT, LocalDate.of(2026, 3, 5));
        service.add(first);
        service.add(second);

        assertEquals(List.of(first, second), service.listByMonth(YearMonth.of(2026, 3)));
    }

    @Test
    void isEmptyWhenNothingMatches() {
        service.add(expense("Concert", "60.00", Category.ENTERTAINMENT, LocalDate.of(2026, 4, 2)));
        assertTrue(service.listByMonth(YearMonth.of(2026, 3)).isEmpty());
    }

    @Test
    void rejectsNullMonth() {
        assertThrows(NullPointerException.class, () -> service.listByMonth(null));
    }
}
