package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ExpenseServiceTest {

    private final ExpenseService service = new ExpenseService(new InMemoryExpenseRepository());

    @Test
    void addStoresExpense() {
        service.add(new Expense("Coffee", new BigDecimal("3.00"), Category.FOOD,
                LocalDate.of(2026, 3, 3)));
        assertEquals(1, service.list().size());
    }

    @Test
    void totalByCategorySumsAmounts() {
        service.add(new Expense("Coffee", new BigDecimal("3.00"), Category.FOOD,
                LocalDate.of(2026, 3, 3)));
        service.add(new Expense("Lunch", new BigDecimal("12.50"), Category.FOOD,
                LocalDate.of(2026, 3, 3)));
        service.add(new Expense("Train", new BigDecimal("8.00"), Category.TRANSPORT,
                LocalDate.of(2026, 3, 4)));
        Map<Category, BigDecimal> totals = service.totalByCategory();
        assertEquals(new BigDecimal("15.50"), totals.get(Category.FOOD));
        assertEquals(new BigDecimal("8.00"), totals.get(Category.TRANSPORT));
    }
}
