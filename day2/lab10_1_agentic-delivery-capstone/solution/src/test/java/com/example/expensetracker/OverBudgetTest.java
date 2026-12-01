package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OverBudgetTest {

    private static final YearMonth MARCH = YearMonth.of(2026, 3);

    private ExpenseService service;

    @BeforeEach
    void setUp() {
        service = new ExpenseService(new InMemoryExpenseRepository());
    }

    private void spend(String amount, Category category, LocalDate date) {
        service.add(new Expense("item", new BigDecimal(amount), category, date));
    }

    @Test
    void overageIsSpentMinusLimit() {
        spend("120.00", Category.FOOD, LocalDate.of(2026, 3, 1));
        spend("80.00", Category.FOOD, LocalDate.of(2026, 3, 31));

        Map<Category, BigDecimal> over = service.overBudget(MARCH, Map.of(Category.FOOD, new BigDecimal("150")));

        assertEquals(0, new BigDecimal("50").compareTo(over.get(Category.FOOD)));
        assertEquals(1, over.size());
    }

    @Test
    void spendingExactlyAtTheLimitIsNotOverEvenWithADifferentScale() {
        spend("50.00", Category.TRANSPORT, LocalDate.of(2026, 3, 10));

        Map<Category, BigDecimal> over = service.overBudget(MARCH, Map.of(Category.TRANSPORT, new BigDecimal("50")));

        assertFalse(over.containsKey(Category.TRANSPORT));
    }

    @Test
    void categoryWithoutALimitIsIgnored() {
        spend("999.00", Category.ENTERTAINMENT, LocalDate.of(2026, 3, 12));

        Map<Category, BigDecimal> over = service.overBudget(MARCH, Map.of(Category.FOOD, new BigDecimal("10")));

        assertTrue(over.isEmpty());
    }

    @Test
    void onlyExpensesInTheRequestedMonthCount() {
        spend("500.00", Category.FOOD, LocalDate.of(2026, 2, 28));
        spend("500.00", Category.FOOD, LocalDate.of(2026, 4, 1));
        spend("20.00", Category.FOOD, LocalDate.of(2026, 3, 15));

        Map<Category, BigDecimal> over = service.overBudget(MARCH, Map.of(Category.FOOD, new BigDecimal("100")));

        assertTrue(over.isEmpty());
    }
}
