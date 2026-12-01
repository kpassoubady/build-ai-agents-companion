# Lab 8.1 Solution: Expense Tracker with the Month Boundary Fixed

A completed snapshot of Lab 8.1. It was written by hand to model a finished lab, not produced by Copilot.

- `src/main/java/.../ExpenseService.java`: `monthlyTotal` includes the first and last day of the month.
- `src/test/java/.../MonthBoundaryTest.java`: three tests that fail on the original code and pass on the fix.
- `.github/workflows/ci.yml`: the `test` job with checkout v7, setup-java v6 Temurin 21, and `mvn -B test`, with no `paths:` filter.
- `.github/CODEOWNERS`: an owner for `/.github/workflows/`. Replace the placeholder with a real account.
- `lab/`: the completed verification log, repair prompt, review rule, reviewer record, and governance matrix.

```bash
mvn -B test
bash ../check.sh solution
```

The run reports 12 tests and no failures.
