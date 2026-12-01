package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MonthBoundaryTest {

    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    private void add(String amount, LocalDate date) {
        service.add(new Expense("Test", new BigDecimal(amount), Category.OTHER, date));
    }

    @Test
    void monthlyTotalIncludesAnExpenseOnTheFirstDay() {
        add("40.00", LocalDate.of(2026, 11, 1));

        assertEquals(new BigDecimal("40.00"), service.monthlyTotal(NOVEMBER));
    }

    @Test
    void monthlyTotalIncludesAnExpenseOnTheLastDay() {
        add("25.00", LocalDate.of(2026, 11, 30));

        assertEquals(new BigDecimal("25.00"), service.monthlyTotal(NOVEMBER));
    }

    @Test
    void monthlyTotalExcludesTheDaysJustOutsideTheMonth() {
        add("10.00", LocalDate.of(2026, 10, 31));
        add("20.00", LocalDate.of(2026, 12, 1));

        assertEquals(BigDecimal.ZERO, service.monthlyTotal(NOVEMBER));
    }
}
