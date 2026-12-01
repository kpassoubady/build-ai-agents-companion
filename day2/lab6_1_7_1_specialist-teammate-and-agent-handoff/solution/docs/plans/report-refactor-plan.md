# Plan: Remove the repeated blocks in ExpenseReport.render

## Goal

Replace the five repeated if-blocks in `ExpenseReport.render` with one loop over the categories, without changing the report text.

## Acceptance criteria

1. A new test pins the exact report text for two categories, and passes both before and after the refactoring.
   Command: `mvn -q test -Dtest=ExpenseReportOutputTest`
2. The empty report is still `No expenses recorded.` followed by a newline.
   Command: `mvn -q test -Dtest=TotalsReportTest#emptyReportSaysNoExpenses`
3. The whole suite passes.
   Command: `mvn -q test`

## Files to change

- `src/main/java/com/example/expensetracker/ExpenseReport.java`
- `src/test/java/com/example/expensetracker/ExpenseReportOutputTest.java` (new file)

## Out of scope

- No change to `ExpenseService`, `Category` or the repositories.
- No change to the wording, the line order or the TOTAL line of the report.
- No edit to `TotalsReportTest`.

## Decisions

- The category order in the report is the declaration order of `Category`, which today is FOOD, TRANSPORT, HOUSING, ENTERTAINMENT, OTHER.
- `TotalsReportTest` cannot guard the refactoring because three of its tests make no assertion about the text, so the characterization test in `ExpenseReportOutputTest` is written and run first.
- The characterization test uses two expenses: Groceries 54.20 in FOOD and Train ticket 18.00 in TRANSPORT.

## Open questions

None
