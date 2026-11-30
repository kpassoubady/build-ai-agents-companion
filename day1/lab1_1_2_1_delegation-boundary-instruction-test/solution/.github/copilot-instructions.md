# Copilot instructions: Personal Expense Tracker

Plain Java 21 and Maven. Build and test with `mvn -q test`.

- Name every JUnit 5 test method `shouldDoXWhenY`, for example `shouldReturnEmptyListWhenNothingMatches`.
- Keep `ExpenseRepository` limited to `save` and `findAll`, and put filtering and aggregation in `ExpenseService`.
