# AGENTS.md

Personal Expense Tracker: a plain Java 21 library that records expenses and totals them by category. Maven and JUnit 5 only.

## Commands
- Build and test: `mvn -q test` (run from the repository root)
- Run one test class: `mvn -q test -Dtest=ExpenseServiceTest`

## Layout
- `src/main/java/com/example/expensetracker`: production code
- `src/test/java/com/example/expensetracker`: JUnit 5 tests

## Boundaries
- Never commit secrets or real financial data.
- Do not edit existing tests to make them pass.

## Verification
Done means `mvn -q test` passes and the change is summarized in one line.
