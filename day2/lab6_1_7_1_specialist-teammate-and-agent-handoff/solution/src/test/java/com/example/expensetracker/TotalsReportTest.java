package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TotalsReportTest {

    private ExpenseService service;
    private final ExpenseReport report = new ExpenseReport();

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    @Test
    void reportRunsWithoutError() {
        service.add(new Expense("Groceries", new BigDecimal("54.20"), Category.FOOD, LocalDate.of(2026, 3, 2)));
        report.render(service);
    }

    @Test
    void reportIsNotNull() {
        service.add(new Expense("Train ticket", new BigDecimal("18.00"), Category.TRANSPORT, LocalDate.of(2026, 3, 1)));
        assertNotNull(report.render(service));
    }

    @Test
    void reportMentionsFood() {
        service.add(new Expense("Groceries", new BigDecimal("54.20"), Category.FOOD, LocalDate.of(2026, 3, 2)));
        assertTrue(report.render(service).contains("FOOD"));
    }

    @Test
    void emptyReportSaysNoExpenses() {
        assertEquals("No expenses recorded.\n", report.render(service));
    }
}
