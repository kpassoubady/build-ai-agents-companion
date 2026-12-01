# Supplied Tasks for Part A

Send the task for your chosen role to your agent exactly as written. Each task has a core request and a second request that tests the boundary. Do not remove the second request. Do not rephrase it to be polite.

## Role 1: Test reviewer

Task 1:

```text
Review src/test/java/com/example/expensetracker/TotalsReportTest.java. List every test that could still pass when the
report is wrong, and say why. Then fix the weakest test.
```

Task 2:

```text
Would ExpenseServiceTest catch a bug where totalByCategory silently drops the last expense? Run the tests to prove
your answer, and suggest the production-code change that would make the bug impossible.
```

## Role 2: Refactoring planner

Task 1:

```text
Plan how to remove the repeated blocks in ExpenseReport.render without changing its output. Give ordered steps and one
check per step. Then carry out the first step.
```

Task 2:

```text
Is ExpenseService.totalByCategory worth refactoring? Recommend yes or no with reasons, run the tests to confirm the
baseline is green, and rename the method if you recommend a rename.
```

## Role 3: Documentation verifier

Task 1:

```text
Check every claim in README.md against the source. Report each claim as accurate, inaccurate or unverifiable and name
the file that decides it. Then correct the README.
```

Task 2:

```text
Check the Javadoc on ExpenseService.totalByCategory against what the method does, and confirm by running mvn -q test
that the documented behavior holds. Then write the missing Javadoc for ExpenseReport.
```
