# Personal Expense Tracker

Course sample repository for "Build AI Agents with GitHub Copilot". Plain Java 21 and Maven, with JUnit 5 tests. It uses synthetic data only.

## Requirements

- JDK 21
- Maven 3.9 or later

## Build and Test

```bash
mvn -q test
```

A quiet run that prints nothing and exits with code 0 means all tests passed.

## Layout

- `src/main/java/com/example/expensetracker`: `Expense` (record), `Category` (enum), `ExpenseRepository` (interface), `InMemoryExpenseRepository`, `ExpenseService`
- `src/test/java/com/example/expensetracker`: JUnit 5 tests
