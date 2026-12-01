# Reject zero and negative amounts when creating an Expense

## Problem

The Expense record accepts any non-null amount, so a typing slip such as -5.00 is stored and silently lowers the category total. Creating an Expense with an amount of zero or less should fail immediately with a clear exception, and every valid amount should keep working as it does today.

## Assumptions

- Zero is not a valid expense amount. A positive amount is one where `BigDecimal.signum()` returns 1.
- The exception type is `IllegalArgumentException` and its message contains the word `amount`.
- A null amount keeps throwing `NullPointerException` from the existing null check.
- The change uses the JDK only. No new dependency is added.

## Allowed files

The agent may change only these files:

- `src/main/java/com/example/expensetracker/Expense.java`
- `src/test/java/com/example/expensetracker/ExpenseAmountTest.java` (new file)

## Acceptance criteria

1. Creating an Expense with amount `-5.00` or `0.00` throws `IllegalArgumentException` whose message contains `amount`. Tests in the new class `ExpenseAmountTest` whose names start with `rejects` cover both values.
   Command: `mvn -q test "-Dtest=ExpenseAmountTest#rejects*"`
2. Creating an Expense with amount `0.01` succeeds and keeps the amount unchanged, and a null amount still throws `NullPointerException`. Tests in `ExpenseAmountTest` whose names start with `accepts` cover both.
   Command: `mvn -q test "-Dtest=ExpenseAmountTest#accepts*"`
3. The whole suite passes and the existing tests are not edited.
   Command: `mvn -q test`

## Non-goals

- Do not validate dates, descriptions or categories.
- Do not change `ExpenseService`, the repository classes or `pom.xml`.
- Do not add a new exception class.
