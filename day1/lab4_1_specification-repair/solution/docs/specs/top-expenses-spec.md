# Specification: Top Expenses

Version: v2

## Goal

Let a user see their largest expenses so they can find where most of their money goes. Add one read-only method to `ExpenseService`.

## Constraints

- Edit only `ExpenseService.java`, and add the new test class `ExpenseServiceTopExpensesTest.java`.
- Keep the existing public signatures of `add`, `list`, and `totalByCategory`. `ExpenseRepository` stays unchanged.
- Add no dependencies. Plain Java 21.
- Do not edit or delete existing tests.

## Acceptance criteria

1. `ExpenseService.topExpenses(int n)` returns a `List<Expense>` with at most `n` expenses.
2. The list is ordered by amount, largest first.
3. Expenses with equal amounts are ordered by date, earliest first.
4. If `n` is less than 1, the method throws `IllegalArgumentException` whose message contains the text `n`.
5. If fewer than `n` expenses are stored, all of them are returned. With no stored expenses the result is an empty list.
6. Calling `topExpenses` leaves `list()` unchanged: same expenses in the same order before and after the call.

## Verification

`mvn -q test -Dtest=ExpenseServiceTopExpensesTest`

Each criterion gets one JUnit 5 test in the new class `ExpenseServiceTopExpensesTest`, named `topExpenses` followed by the behavior. Criterion 6 compares `list()` before and after the call. Before the work this command fails with "No tests matching pattern", because the class does not exist yet. After the work a quiet run with exit code 0 means every test for the six criteria passed.

## Stop conditions

- Stop and ask if a criterion cannot be met without changing a signature listed under Constraints.
- Stop after two failed attempts at the same failing test and report the failure output.
- Never edit, delete, skip, or weaken an existing test to make the run pass.

## Revision log

- v1: first draft with four criteria.
- v2: changed the verification command to name a test class that does not exist yet, so it fails before the work and cannot pass by accident (v1's plain `mvn -q test` was already green), made criterion 4 testable by naming the exception type and message, made criterion 6 testable by comparing `list()` before and after, and added criteria 3 and 5 because the v1 plan said nothing about equal amounts or about fewer than `n` expenses.
