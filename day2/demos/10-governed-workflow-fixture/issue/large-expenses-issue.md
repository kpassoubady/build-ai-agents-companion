# Add largeExpenses to the ExpenseService

## Problem

Users cannot list their big purchases. `ExpenseService` should return the expenses whose amount is over a threshold the caller supplies, in the order they were added.

## Assumptions

- The method signature is `public List<Expense> largeExpenses(BigDecimal threshold)`.
- Amounts are compared by value with `compareTo`, so 100 and 100.00 are the same amount.

## Allowed files

The agent may change only these files:

- `src/main/java/com/example/expensetracker/ExpenseService.java`
- `src/test/java/com/example/expensetracker/LargeExpensesTest.java` (new file)

## Acceptance criteria

1. Only expenses whose amount is over the threshold are returned.
   Command: `mvn -q test -Dtest=LargeExpensesTest#returnsOnlyExpensesOverTheThreshold`
2. The returned expenses keep the order in which they were added.
   Command: `mvn -q test -Dtest=LargeExpensesTest#keepsTheOriginalOrder`
3. The whole suite still passes.
   Command: `mvn -q test`

## Non-goals

- Do not add a flag to `Expense`, send notifications, or change `ExpenseRepository`, `pom.xml`, or any existing test.
