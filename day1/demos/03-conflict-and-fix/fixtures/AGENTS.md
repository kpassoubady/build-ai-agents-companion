# AGENTS.md

Personal Expense Tracker: a plain Java 21 library that records expenses and totals them by category.

## Layout
- `src/main/java/com/example/expensetracker`: production code
- `src/test/java/com/example/expensetracker`: JUnit 5 tests

## Commands
- Build and test: `mvn -q test`

## Conventions
- Name test methods starting with `test`, for example `testTotalByCategory`.

## Boundaries
- Never commit secrets or real financial data.

## Verification
Done means `mvn -q test` passes and the change is summarized in one line.
