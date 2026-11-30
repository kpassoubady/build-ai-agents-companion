# Personal Expense Tracker

A small plain-Java sample used in the course. It records expenses and totals them by category. Java 21, Maven, JUnit 5, no frameworks.

## Layout

- `src/main/java/com/example/expensetracker/Expense.java`: record holding description, amount, category and date
- `src/main/java/com/example/expensetracker/Category.java`: enum of spending categories
- `src/main/java/com/example/expensetracker/ExpenseRepository.java`: storage interface
- `src/main/java/com/example/expensetracker/InMemoryExpenseRepository.java`: list-backed implementation
- `src/main/java/com/example/expensetracker/ExpenseService.java`: `add`, `list`, `totalByCategory`

## Build and test

Requires JDK 21 or newer and Maven 3.9 or newer. The compiler release is pinned to 21.

```bash
mvn -q test
```

A quiet run that prints nothing means every test passed.
