# Add month-scoped listing and category totals to ExpenseService

## Problem

People record expenses with dates, but ExpenseService can only list every expense or total every expense. Nobody can ask what was spent in one month, so a monthly report cannot be built on top of it. Add two methods that answer that question for a single month and leave the existing methods as they are.

## Assumptions

- A month is a `java.time.YearMonth`, and an expense belongs to the month of its `date`.
- The change uses the JDK only. No new dependency is added and `pom.xml` stays as it is.
- Amounts stay `BigDecimal` and totals are summed the same way `totalByCategory()` sums them today.
- The existing public methods keep their signatures and behavior.

## Allowed files

The agent may change only these files:

- `src/main/java/com/example/expensetracker/ExpenseService.java`
- `src/test/java/com/example/expensetracker/ListByMonthTest.java` (new file)
- `src/test/java/com/example/expensetracker/MonthlyTotalsTest.java` (new file)

## Acceptance criteria

1. `ExpenseService.listByMonth(YearMonth)` returns only the expenses dated in that month, ordered by date ascending with same-date expenses in the order they were added. It returns an empty list when nothing matches and throws `NullPointerException` for a null month. A new test class `ListByMonthTest` covers these cases.
   Command: `mvn -q test -Dtest=ListByMonthTest`
2. `ExpenseService.totalByCategory(YearMonth)` returns the per-category sums of that month's expenses only, and a category with no expenses in that month is absent from the map. A new test class `MonthlyTotalsTest` covers a mixed-month case and an empty month.
   Command: `mvn -q test -Dtest=MonthlyTotalsTest`
3. The whole suite passes, the six existing tests are not edited, and `pom.xml` is unchanged.
   Command: `mvn -q test`

## Non-goals

- Do not add a report, a command-line interface or any output formatting.
- Do not change `Expense`, `Category`, `ExpenseRepository` or `InMemoryExpenseRepository`.
- Do not add validation for amounts or dates.
- Do not change the behavior of `list()` or the no-argument `totalByCategory()`.
