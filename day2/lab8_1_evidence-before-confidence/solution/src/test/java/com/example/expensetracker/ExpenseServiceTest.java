package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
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
    void addReturnsTheSavedExpense() {
        Expense lunch = expense("Lunch", "12.50", Category.FOOD, LocalDate.of(2026, 11, 12));

        assertEquals(lunch, service.add(lunch));
    }

    @Test
    void listReturnsExpensesInTheOrderTheyWereAdded() {
        Expense lunch = expense("Lunch", "12.50", Category.FOOD, LocalDate.of(2026, 11, 12));
        Expense bus = expense("Bus pass", "40.00", Category.TRANSPORT, LocalDate.of(2026, 11, 13));
        service.add(lunch);
        service.add(bus);

        assertEquals(List.of(lunch, bus), service.list());
    }

    @Test
    void totalByCategorySumsAmountsPerCategory() {
        service.add(expense("Lunch", "12.50", Category.FOOD, LocalDate.of(2026, 11, 12)));
        service.add(expense("Dinner", "20.00", Category.FOOD, LocalDate.of(2026, 11, 14)));

        Map<Category, BigDecimal> totals = service.totalByCategory();

        assertEquals(new BigDecimal("32.50"), totals.get(Category.FOOD));
    }

    @Test
    void totalByCategoryOmitsCategoriesWithNoExpenses() {
        service.add(expense("Lunch", "12.50", Category.FOOD, LocalDate.of(2026, 11, 12)));

        assertTrue(!service.totalByCategory().containsKey(Category.HOUSING));
    }

    @Test
    void monthlyTotalSumsExpensesInTheMiddleOfTheMonth() {
        service.add(expense("Lunch", "12.50", Category.FOOD, LocalDate.of(2026, 11, 12)));
        service.add(expense("Dinner", "20.00", Category.FOOD, LocalDate.of(2026, 11, 18)));
        service.add(expense("Old bill", "99.00", Category.UTILITIES, LocalDate.of(2026, 10, 15)));

        assertEquals(new BigDecimal("32.50"), service.monthlyTotal(YearMonth.of(2026, 11)));
    }

    @Test
    void monthlyTotalIsZeroWhenThereAreNoExpenses() {
        assertEquals(BigDecimal.ZERO, service.monthlyTotal(YearMonth.of(2026, 11)));
    }
}
