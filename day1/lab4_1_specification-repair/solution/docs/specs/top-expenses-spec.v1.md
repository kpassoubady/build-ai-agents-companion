# Specification: Top Expenses

Version: v1

## Goal

Let a user see their largest expenses so they can find where most of their money goes. Add one read-only method to `ExpenseService`.

## Constraints

- Edit only `ExpenseService.java` and `ExpenseServiceTest.java`.
- Keep the existing public signatures of `add`, `list`, and `totalByCategory`.
- Add no dependencies. Plain Java 21.
- Do not edit or delete existing tests.

## Acceptance criteria

1. `ExpenseService.topExpenses(int n)` returns a `List<Expense>` with at most `n` expenses.
2. The list is ordered by amount, largest first.
3. An invalid `n` is rejected.
4. Calling `topExpenses` leaves the stored expenses unchanged.

## Verification

`mvn -q test`

Each criterion gets one JUnit 5 test in `ExpenseServiceTest`. A quiet run with exit code 0 means every test passed.

## Stop conditions

- Stop and ask if a criterion cannot be met without changing a signature listed under Constraints.
- Stop after two failed attempts at the same failing test and report the failure output.

## Revision log

- v1: first draft with four criteria.
