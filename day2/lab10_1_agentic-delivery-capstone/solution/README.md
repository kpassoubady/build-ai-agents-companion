# Personal Expense Tracker

A small plain-Java library that records expenses and totals them by category. Java 21, Maven, JUnit 5, no frameworks.

## Layout

- `src/main/java/com/example/expensetracker/`: production code (`Expense`, `Category`, `ExpenseRepository`, `InMemoryExpenseRepository`, `ExpenseService`)
- `src/test/java/com/example/expensetracker/`: JUnit 5 tests

## Build and test

Requires JDK 21 or newer and Maven 3.9 or newer.

```bash
mvn -q test
```

A quiet run that prints nothing means every test passed.
