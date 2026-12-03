# Fallback Plan (illustrative, not a recorded Copilot output)

Use this only if Copilot is unavailable or the plan it gives you is unusable. The course authors wrote it to show what a plan for `spec-missing-criterion.md` can look like. It is not a recorded Copilot output.

1. Read `ExpenseService`, `ExpenseRepository`, and `ExpenseServiceTest`.
2. Add `public Map<Month, BigDecimal> totalByMonth()` to `ExpenseService`.
3. Group `repository.findAll()` by `expense.date().getMonth()` and sum `amount` with `BigDecimal::add` into an `EnumMap`.
4. Add JUnit 5 tests: `totalByMonthSumsEachMonth`, `totalByMonthOmitsMonthsWithoutExpenses`, `totalByMonthLeavesListUnchanged`.
5. Run `mvn -q test`.

Scoring against `spec-missing-criterion.md`: criteria 1, 2, and 3 each have a step and a test, so the plan scores full marks. The plan is still wrong for users with more than one year of data, and nothing written down says so.
