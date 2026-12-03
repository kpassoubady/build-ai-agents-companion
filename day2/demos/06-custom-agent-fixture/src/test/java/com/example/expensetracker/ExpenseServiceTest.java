package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Deliberately weak test class for the Session 6 demo. It compiles and passes,
 * and it protects almost nothing. Do not fix it: the review exercise depends on it.
 */
class ExpenseServiceTest {

    private static final ExpenseService service = new ExpenseService(new InMemoryExpenseRepository());

    @Test
    void test1() {
        service.add(new Expense("Lunch", new BigDecimal("12.50"), Category.FOOD, LocalDate.of(2026, 11, 30)));
    }

    @Test
    void test2() {
        assertNotNull(service.list());
        assertTrue(true);
    }

    @Test
    void test3() {
        service.add(new Expense("Bus pass", new BigDecimal("40.00"), Category.TRANSPORT, LocalDate.now()));
        service.add(new Expense("Groceries", new BigDecimal("30.25"), Category.FOOD, LocalDate.now()));
        Map<Category, BigDecimal> totals = service.totalByCategory();
        assertTrue(totals.size() > 0);
        assertEquals(40.00, totals.get(Category.TRANSPORT).doubleValue());
    }

    @Test
    void test4() {
        try {
            new Expense("Refund", new BigDecimal("-5.00"), Category.OTHER, LocalDate.of(2026, 11, 30));
        } catch (Exception e) {
            // expected
        }
    }

    @Disabled
    @Test
    void test5() {
        assertEquals(0, service.list().size());
    }
}
