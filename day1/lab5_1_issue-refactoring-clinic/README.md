# Lab 5.1: Issue Refactoring Clinic

Rewrite a poorly scoped issue from the Personal Expense Tracker into a standalone issue that the GitHub Copilot cloud agent can pick up, and prove it is ready with an executable check.

## Scenario

A teammate filed the issue in `start/issue/poor-issue.md`. It is vague, it mixes four different requests, and nobody could verify a pull request against it. You are the maintainer who has to make it assignable to the Copilot cloud agent today. The agent reads the issue once, at assignment, and works alone on a branch, so the issue must carry everything the agent needs.

## Objectives

- Choose one bounded slice from a vague request and say what stays out.
- Write assumptions, the files the agent may change, three testable acceptance criteria with a command each, and non-goals.
- Use the agent success checklist and `tools/CheckIssue.java` to find and fix what is missing.

## Time Budget (40 minutes)

| Minutes | Activity |
| :--- | :--- |
| 0 to 3 | Work alone: read `poor-issue.md` and mark every phrase you could not test |
| 3 to 8 | Pairs: run the baseline commands below and read `ExpenseService.java` and its tests |
| 8 to 28 | Pairs: fill in `issue/my-issue.md` (driver writes, navigator challenges every criterion) |
| 28 to 35 | Run the checks, fix failures, swap driver, run again |
| 35 to 40 | Share-out |

## Setup

You need JDK 21 or newer and Maven 3.9 or newer. The project pins `maven.compiler.release` to 21. Work only inside `start/`.

```bash
cd start
mvn -q test
java tools/CheckIssue.java issue/poor-issue.md
```

The first command prints nothing when the six existing tests pass. The second command is your first failing check. It fails because the poor issue has no sections, no files, no criteria and no commands.

## What You May Change

Edit only `start/issue/my-issue.md`. It is a copy of the issue template in `start/.github/ISSUE_TEMPLATE/agent-ready-issue.md`. Do not edit anything under `src/`, `pom.xml` or `tools/`. Do not weaken or edit `CheckIssue.java` to make a check pass, and do not ask a coding assistant to do so.

The template puts every instruction in visible text. Keep it that way. The agent does not receive HTML comments, so guidance written inside an HTML comment is invisible to it, and `CheckIssue.java` fails the issue if one appears. The agent also does not see comments added to the issue after assignment, so nothing may be left for a follow-up comment.

## Steps

1. Pick one slice. The poor issue asks for a monthly view, trustworthy totals, speed, validation, nicer reporting and a friendlier experience. A bounded issue covers one of them. Write the choice as the title, for example "Add X to the Y service", and state the problem as current behavior versus wanted behavior.
2. Read the code. Optional prompt for Copilot Chat in VS Code, to be reviewed by you before you use anything it says.

   ```text
   I am working in a Java 21 Maven project. Read src/main/java/com/example/expensetracker/ExpenseService.java
   and src/test/java/com/example/expensetracker/ExpenseServiceTest.java. Do not edit any file. List the public
   methods, the behavior each existing test pins down, and one input that no existing test covers.
   ```

3. Write the assumptions the agent may rely on, such as the Java types to use and what must not change.
4. Name the allowed files. Name each file exactly. A file the agent must create is written with `(new file)` after its path. A wildcard or a folder fails the check.
5. Write exactly three acceptance criteria. Each describes one observable behavior and ends with a `Command:` line that runs on your machine. A command that is already green on the unmodified repository cannot detect the new behavior, so at least one of yours must start red.
6. Write non-goals that fence off the nearby work you chose not to include.
7. Run the checks.

   ```bash
   java tools/CheckIssue.java issue/my-issue.md
   java tools/CheckIssue.java issue/my-issue.md --expect-red
   ```

   The second command runs your three commands in the repository. A command that fails because a test class does not exist yet is reported as expected red. A command that cannot run is reported as broken.

## Human Review Checkpoints

Before you run the checks, the navigator reads the criteria aloud and answers two questions for each one. What exact output tells me this failed? Could a pull request pass this command and still be wrong? A criterion that fails the second question needs another sentence or another command.

When the tool reports a failure, read its message, fix the issue text, and rerun. Do not paste the checker output into a coding assistant and accept a rewrite without reading it.

## Completion Levels

| Level | Evidence |
| :--- | :--- |
| Basic | `java tools/CheckIssue.java issue/my-issue.md` ends with `RESULT: PASS` |
| Intermediate | `java tools/CheckIssue.java issue/my-issue.md --expect-red` ends with `RESULT: PASS` and you can name which command is red and why |
| Stretch | You implement your own issue by hand or in agent mode, then rerun with `--run` until every command is green and the existing tests still pass |

## Definition of Done

`issue/my-issue.md` passes the intermediate check, you ticked every item in `issue/agent-success-checklist.md` including the three that need your judgment, and a teammate who has not seen the poor issue could assign it without asking you a question.

## Share-Out

Each pair reports three facts from its own run: the slice you chose and the slice you left out, the first check that failed on your draft, and the command you changed after reading its output.

## Help

Look first at the message printed next to each failing check. Then re-read the checklist item with the same name. Then ask a neighbor pair. The `solution/` folder holds one valid answer in `solution/issue/my-issue.md` and a reference repository in which that issue's work is finished, so its commands are green. Open it only after you have a draft that you cannot improve.

## Folder Layout

| Path | Purpose |
| :--- | :--- |
| `start/` | Independent snapshot of the Personal Expense Tracker plus the lab files |
| `start/issue/poor-issue.md` | The poorly scoped issue |
| `start/issue/my-issue.md` | Your working copy of the template |
| `start/issue/agent-success-checklist.md` | The agent success checklist |
| `start/.github/ISSUE_TEMPLATE/agent-ready-issue.md` | The issue template you would use on GitHub |
| `start/tools/CheckIssue.java` | The acceptance check, run with `java` and no build step |
| `solution/` | The same snapshot with one finished issue and the finished work behind it |

## Instructor Notes

The cloud agent is not needed for this lab. Participants who want to try an assignment afterwards do it on their own fork, after the instructor has confirmed in the live GitHub UI that issue assignment works on the delivery account. Before class, verify the following and record the result in the dry-run checklist in the demo runbook: how Copilot is assigned to an issue in the current UI, whether the agent environment can download Maven dependencies, and whether the setup steps install Java 21. None of these is verified in the course research, and no criterion in this lab depends on them because every command runs locally.

Verified for this lab: `mvn -q test` passes on `start/` with 6 tests and on `solution/` with 12 tests. `java tools/CheckIssue.java ../solution/issue/my-issue.md --expect-red`, run from `start/`, passes with two red commands and one green command. Run from `solution/`, `java tools/CheckIssue.java issue/my-issue.md --run` passes with three green commands. The poor issue and the unfilled template fail.
