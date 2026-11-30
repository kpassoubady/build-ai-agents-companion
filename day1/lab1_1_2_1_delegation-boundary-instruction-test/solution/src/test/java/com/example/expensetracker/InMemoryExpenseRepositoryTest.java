package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class InMemoryExpenseRepositoryTest {

    @Test
    void startsEmpty() {
        assertTrue(new InMemoryExpenseRepository().findAll().isEmpty());
    }

    @Test
    void savedExpenseIsReturned() {
        InMemoryExpenseRepository repository = new InMemoryExpenseRepository();
        repository.save(new Expense("Bus", new BigDecimal("2.75"), Category.TRANSPORT,
                LocalDate.of(2026, 3, 2)));
        assertEquals(1, repository.findAll().size());
    }
}
