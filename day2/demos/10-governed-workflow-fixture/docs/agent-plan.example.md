# Agent plan

Fallback example of an approved plan. In the walkthrough Copilot writes `docs/agent-plan.md`; copy this file there only if Copilot is unavailable or you are using the saved run instead.

## Files the agent will change
- `src/main/java/com/example/expensetracker/ExpenseService.java`
- `src/test/java/com/example/expensetracker/LargeExpensesTest.java` (new file)

## Steps
1. Write `LargeExpensesTest` with the two behaviors from the issue and run it. It must fail first.
2. Add `largeExpenses` to `ExpenseService`, filtering `repository.findAll()` with `compareTo`.
3. Run the three criteria commands.

## Tests to add or change
- `returnsOnlyExpensesOverTheThreshold` and `keepsTheOriginalOrder`.

## Verification
`mvn -q test -Dtest=LargeExpensesTest` then `mvn -q test`.

## Stop conditions
Stop after two failed attempts. Stop if any file outside the list must change.

STATUS: APPROVED by you
