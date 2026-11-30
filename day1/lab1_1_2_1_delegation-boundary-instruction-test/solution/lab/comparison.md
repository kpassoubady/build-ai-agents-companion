# Part B: Comparison

> Sample answer for instructors and for checking your work after you try the lab yourself. Your reasons and your diffs will differ. The two diffs here were written by hand to model the expected shape. They are not Copilot output.

- Request: Add ExpenseService.listByCategory(Category category) returning the expenses in that category. Include unit tests. Verify with mvn -q test.
- Rule 1: Name every JUnit 5 test method shouldDoXWhenY.
- Rule 2: Keep ExpenseRepository limited to save and findAll, and put filtering in ExpenseService.
- Rule tested: Name every JUnit 5 test method shouldDoXWhenY.
- Evidence line: void shouldReturnOnlyMatchingExpensesWhenCategoryIsGiven() {
- Changed lines before: 31
- Changed lines after: 26
- Files touched before: 4
- Files touched after: 2

## Comparison

Without the file, the change touched four files: it added findByCategory to the ExpenseRepository interface and its in-memory class, and named its tests listByCategoryReturnsOnlyMatchingExpenses and listByCategoryReturnsEmptyListWhenNothingMatches. With the two rules, it touched two files, filtered in ExpenseService, and named the tests shouldReturnOnlyMatchingExpensesWhenCategoryIsGiven and shouldReturnEmptyListWhenNothingMatchesCategory. Rule 1 explains the names and rule 2 explains the smaller diff, which is five lines shorter and easier to review. Both runs passed mvn -q test, so the rules changed style and placement, not correctness. One run each cannot rule out ordinary variation.
