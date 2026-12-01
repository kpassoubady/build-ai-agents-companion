# Lab 8.1 Start: Expense Tracker with a Month Boundary Bug

Plain Java 21, Maven and JUnit 5. This snapshot has one bug in `ExpenseService.monthlyTotal`, an incomplete workflow in `.github/workflows/ci.yml`, and the lab files in `lab/`. Follow the lab README in the parent folder.

```bash
mvn -B test
```

All 9 supplied tests pass, because none of them dates an expense on the first or last day of a month. That green result is why a failing test comes first.
