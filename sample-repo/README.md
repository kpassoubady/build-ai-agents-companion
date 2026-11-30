# Personal Expense Tracker (Sample Repository)

Shared baseline project for the course Build AI Agents with GitHub Copilot. It is a small plain Java 21 application built with Maven and JUnit 5. It does not use Spring Boot.

## Requirements

JDK 21 and Maven. Check both with:

```bash
java -version
mvn -version
```

Both commands must report Java 21.

## Build and Test

Run from this folder:

```bash
mvn -q test
```

A quiet run with no errors means the build compiled and all tests passed. Use `mvn test` to see the test counts.

## Layout

| Path | Purpose |
| :--- | :--- |
| `src/main/java/com/example/expensetracker/Expense.java` | Record for one expense, rejects amounts of zero or less |
| `src/main/java/com/example/expensetracker/Category.java` | Enum of spending categories |
| `src/main/java/com/example/expensetracker/ExpenseRepository.java` | Storage interface |
| `src/main/java/com/example/expensetracker/InMemoryExpenseRepository.java` | In-memory implementation |
| `src/main/java/com/example/expensetracker/ExpenseService.java` | `add`, `list`, and `totalByCategory` |
| `src/test/java/com/example/expensetracker/ExpenseServiceTest.java` | JUnit 5 tests |

Course labs add their own instruction files, issues, and workflows on top of this baseline.
