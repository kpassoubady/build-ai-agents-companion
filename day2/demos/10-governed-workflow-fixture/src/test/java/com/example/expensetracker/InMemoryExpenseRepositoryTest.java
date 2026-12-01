package com.example.expensetracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class InMemoryExpenseRepositoryTest {

    private static Expense sample() {
        return new Expense("Bus pass", new BigDecimal("40.00"), Category.TRANSPORT, LocalDate.of(2026, 3, 1));
    }

    @Test
    void savedExpenseIsReturnedByFindAll() {
        InMemoryExpenseRepository repository = new InMemoryExpenseRepository();
        repository.save(sample());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void findAllReturnsAnUnmodifiableSnapshot() {
        InMemoryExpenseRepository repository = new InMemoryExpenseRepository();
        repository.save(sample());
        assertThrows(UnsupportedOperationException.class, () -> repository.findAll().clear());
    }
}
