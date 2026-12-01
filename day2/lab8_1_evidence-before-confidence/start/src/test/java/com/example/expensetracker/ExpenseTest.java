package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ExpenseTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 30);

    @Test
    void zeroAmountIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Expense("Free sample", BigDecimal.ZERO, Category.FOOD, DAY));
    }

    @Test
    void negativeAmountIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Expense("Refund", new BigDecimal("-5.00"), Category.OTHER, DAY));
    }

    @Test
    void nullDescriptionIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Expense(null, new BigDecimal("5.00"), Category.OTHER, DAY));
    }
}
