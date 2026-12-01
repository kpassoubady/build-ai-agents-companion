# AGENTS.md

Personal Expense Tracker: a plain Java 21 library that records expenses and totals them by category. Maven and JUnit 5 only.

## Commands
- Build and test: `mvn -q test` (run from the repository root)

## Layout
- `src/main/java/com/example/expensetracker`: production code
- `src/test/java/com/example/expensetracker`: JUnit 5 tests

## Boundaries
- `ExpenseRepository` stays limited to `save` and `findAll`. Filtering happens in `ExpenseService`.
- Do not edit existing tests to make them pass.

## Working agreement
- Write your plan to `docs/agent-plan.md` and stop. Change code only after a person sets `STATUS: APPROVED` in that file.
