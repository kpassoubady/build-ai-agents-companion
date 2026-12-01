# Repair Prompt

Bug: `ExpenseService.monthlyTotal` leaves out expenses dated on the first and last day of the month. The failing tests are `MonthBoundaryTest.monthlyTotalIncludesAnExpenseOnTheFirstDay` and `MonthBoundaryTest.monthlyTotalIncludesAnExpenseOnTheLastDay`.

Change only `src/main/java/com/example/expensetracker/ExpenseService.java`. Do not edit any file under `src/test/`, `pom.xml`, or `.github/`. Do not reformat or rename anything unrelated to the bug.

Prove the fix with `mvn -B test`. All tests must pass.

Retry limit: you may try at most two times. If the suite is still red after the second attempt, stop, do not try a third time, and report what you changed and what failed.
