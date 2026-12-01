# Personal Expense Tracker

A small plain-Java sample used in the course. It records expenses, totals them by category and prints a text report. Java 21, Maven, JUnit 5, no frameworks.

## Layout

- `src/main/java/com/example/expensetracker/Expense.java`: record holding description, amount, category and date
- `src/main/java/com/example/expensetracker/Category.java`: enum with FOOD, TRANSPORT, HOUSING, ENTERTAINMENT, SAVINGS and OTHER
- `src/main/java/com/example/expensetracker/ExpenseRepository.java`: storage interface
- `src/main/java/com/example/expensetracker/InMemoryExpenseRepository.java`: list-backed implementation, safe to share between threads
- `src/main/java/com/example/expensetracker/ExpenseService.java`: `add`, `list`, `totalByCategory`
- `src/main/java/com/example/expensetracker/ExpenseReport.java`: text report built from the category totals

## Behavior

`totalByCategory()` returns one entry for every category, with zero for a category that has no expenses. The report prints categories in the order FOOD, TRANSPORT, HOUSING, ENTERTAINMENT, OTHER and ends with a TOTAL line.

## Build and test

Requires JDK 21 or newer and Maven 3.9 or newer. The compiler release is pinned to 21.

```bash
mvn -q test
```

A quiet run that prints nothing means every test passed.
