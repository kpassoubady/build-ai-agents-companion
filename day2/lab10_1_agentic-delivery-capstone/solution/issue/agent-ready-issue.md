# Add overBudget to the ExpenseService

## Problem

Users cannot see which spending categories went over their monthly budget. For a given month, `ExpenseService` should return each category whose total spending is over its limit, together with the amount over. Today nothing in the service compares spending with a limit.

## Assumptions

- The method signature is `public Map<Category, BigDecimal> overBudget(YearMonth month, Map<Category, BigDecimal> limits)`.
- Limits are passed in by the caller. They are not stored.
- The month includes its first and last day. Spending is summed per category with `BigDecimal` and compared with `compareTo`.
- The result maps a category to spent minus limit.

## Allowed files

The agent may change only these files:

- `src/main/java/com/example/expensetracker/ExpenseService.java`
- `src/test/java/com/example/expensetracker/OverBudgetTest.java` (new file)

## Acceptance criteria

1. A category whose spending in the month is over its limit is returned with spent minus limit as the value.
   Command: `mvn -q test -Dtest=OverBudgetTest#overageIsSpentMinusLimit`
2. Spending exactly equal to the limit, even when the scales differ (50.00 against 50), is not returned.
   Command: `mvn -q test -Dtest=OverBudgetTest#spendingExactlyAtTheLimitIsNotOverEvenWithADifferentScale`
3. A category without a limit is ignored, and expenses outside the requested month do not count.
   Command: `mvn -q test -Dtest=OverBudgetTest#categoryWithoutALimitIsIgnored+onlyExpensesInTheRequestedMonthCount`

## Non-goals

- Do not send email alerts or build a dashboard. Those are phase two.
- Do not store limits, and do not change `ExpenseRepository`, `pom.xml`, or any existing test.
