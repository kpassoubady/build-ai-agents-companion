package com.example.expensetracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Application logic for recording and summarizing expenses. */
public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public Expense add(Expense expense) {
        repository.save(expense);
        return expense;
    }

    public List<Expense> list() {
        return repository.findAll();
    }

    /** Sums amounts per category. Categories with no expenses are not included. */
    public Map<Category, BigDecimal> totalByCategory() {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Expense expense : repository.findAll()) {
            totals.merge(expense.category(), expense.amount(), BigDecimal::add);
        }
        return totals;
    }

    /** Sums the amounts of every expense dated within the given month, first and last day included. */
    public BigDecimal monthlyTotal(YearMonth month) {
        LocalDate first = month.atDay(1);
        LocalDate last = month.atEndOfMonth();
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : repository.findAll()) {
            LocalDate date = expense.date();
            if (!date.isBefore(first) && !date.isAfter(last)) {
                total = total.add(expense.amount());
            }
        }
        return total;
    }
}
