# Plan From Copilot Agent Mode

This is a sample plan written by the course authors in the style of an agent mode plan. It is illustrative and is not a recorded Copilot output. Your own plan will differ in wording and in the gaps it leaves.

## Plan after specification v1

1. Read `ExpenseService`, `ExpenseRepository`, and `ExpenseServiceTest`.
2. Add `public List<Expense> topExpenses(int n)` to `ExpenseService`.
3. Fetch `repository.findAll()`, sort by `amount` descending with `Comparator.comparing(Expense::amount).reversed()`, and keep the first `n` with `limit(n)`.
4. Add a guard clause for an invalid `n`.
5. Add JUnit 5 tests: `topExpensesReturnsAtMostN` and `topExpensesOrdersByAmountDescending`.
6. Run `mvn -q test -Dtest=ExpenseServiceTopExpensesTest`.

## Plan after specification v2

1. Read `ExpenseService`, `ExpenseRepository`, and `ExpenseServiceTest`.
2. Add `public List<Expense> topExpenses(int n)` to `ExpenseService`.
3. Start the method with `if (n < 1) throw new IllegalArgumentException("n must be at least 1, was " + n)`.
4. Stream `repository.findAll()`, sort with `Comparator.comparing(Expense::amount).reversed().thenComparing(Expense::date)`, apply `limit(n)`, and collect with `toList()`. The stream does not modify the repository list.
5. Add one JUnit 5 test per criterion: `topExpensesReturnsAtMostN`, `topExpensesOrdersByAmountDescending`, `topExpensesBreaksTiesByEarliestDate`, `topExpensesRejectsNLessThanOne`, `topExpensesReturnsAllWhenFewerThanN`, `topExpensesLeavesListUnchanged`.
6. Run `mvn -q test -Dtest=ExpenseServiceTopExpensesTest` and report which criteria each test covers.
