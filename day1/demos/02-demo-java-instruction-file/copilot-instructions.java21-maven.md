# Copilot instructions: Personal Expense Tracker

Plain Java 21 and Maven. No Spring Boot. Package `com.example.expensetracker`.

## Commands

- Build and test: `mvn -q test`. All tests must pass before you finish.

## Architecture

- `ExpenseService` holds business logic and depends only on the `ExpenseRepository` interface.
- Keep `ExpenseRepository` limited to `save` and `findAll`. Filter and aggregate in `ExpenseService`.
- `Expense` is a record. Keep its validation in the compact constructor.

## Testing

- Use JUnit 5 only. Name test methods `shouldDoXWhenY`.
- Put service tests in `ExpenseServiceTest`.

## Boundaries

- Do not add dependencies to `pom.xml`.
- Use Java 21 features only. No preview features.
