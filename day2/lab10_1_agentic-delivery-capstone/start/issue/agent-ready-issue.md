# Add overBudget to the ExpenseService

## Problem

Users cannot see which spending categories went over their monthly budget. For a given month, `ExpenseService` should return each category whose total spending is over its limit, together with the amount over. Today nothing in the service compares spending with a limit.

## Assumptions

- The method signature is `public Map<Category, BigDecimal> overBudget(YearMonth month, Map<Category, BigDecimal> limits)`.
- Limits are passed in by the caller. They are not stored.
- The month includes its first and last day. Spending is summed per category with `BigDecimal` and compared with `compareTo`.
- The result maps a category to spent minus limit.

## Allowed files

The agent may change only these files. Add `(new file)` after a path that does not exist yet:

- `[REPLACE: path/to/File.java]`

## Acceptance criteria

1. [REPLACE: behavior 1, an over-limit category returns the amount over]
   Command: `[REPLACE: a command that runs one named test on your machine]`
2. [REPLACE: behavior 2, spending exactly at the limit, even when 50.00 meets 50]
   Command: `[REPLACE: command]`
3. [REPLACE: behavior 3, a category with no limit is ignored and only the requested month counts]
   Command: `[REPLACE: command]`

## Non-goals

- [REPLACE: one thing the agent must not do in this task]
