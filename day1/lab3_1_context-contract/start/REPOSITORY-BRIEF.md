# Repository Brief: Personal Expense Tracker

This brief is the single source of facts for Lab 3.1. Use it to repair `AGENTS.md`. Nothing outside this folder is needed.

## What the project is

A small plain Java 21 library that records expenses and totals them by category. It uses Maven and JUnit 5. It does not use Spring Boot.

## Facts an agent cannot guess

| Fact | Value |
| :--- | :--- |
| Java version | 21 (`maven.compiler.release` in `pom.xml`) |
| Build and test command | `mvn -q test` (run from the repository root) |
| Run one test class | `mvn -q test -Dtest=ExpenseServiceTest` |
| Production code | `src/main/java/com/example/expensetracker` |
| Tests | `src/test/java/com/example/expensetracker` |
| Done means | `mvn -q test` passes and the change is summarized in one line |

## Rules the team already wrote down

The team keeps Copilot-specific rules in `.github/copilot-instructions.md`. AGENTS.md holds cross-agent project facts. A rule that exists in one file must not be repeated or contradicted in the other.

## What does not belong in AGENTS.md

Anything tied to one task, one issue, one person, or one deadline. It goes stale after the task closes, yet an always-on file is sent with every request.
