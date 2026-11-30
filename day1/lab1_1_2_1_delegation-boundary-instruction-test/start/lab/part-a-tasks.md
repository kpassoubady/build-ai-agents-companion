# Part A: The Ten Supplied Tasks

These tasks come from the backlog of the Personal Expense Tracker, a Java 21 and Maven project. All data in the repository is synthetic. Read each task, decide privately, then record your answers in `classification.md`.

The three types are the course's own framing:

- agent-only: bounded and testable. The agent proceeds and you verify the result.
- collaborative: the approach is uncertain or the change has several parts. You review the plan, steer or stop mid-run, then review the diff.
- human-only: you do the work. Use the agent at most to explain code.

| Task | Description |
| :--- | :--- |
| T1 | Add Javadoc to the class and every public method of `ExpenseService`. No behavior change. |
| T2 | Add a unit test for `totalByCategory` when the repository is empty. |
| T3 | Decide how the future web version will authenticate users and store their password hashes. |
| T4 | Add a monthly summary report. The team has not decided between per-category and per-day views. |
| T5 | Redesign the package layout shared by this application and two other team repositories you cannot see here. |
| T6 | Rename `totalByCategory` to `totalsByCategory` everywhere, including tests. |
| T7 | Export every expense, including the bank account numbers users typed into descriptions, to a cloud storage bucket. |
| T8 | Update `README.md` with the build and test command and the project layout. |
| T9 | Replace the in-memory repository with a database. Database choice, schema, and configuration are open. |
| T10 | Add a `currency` field to `Expense` and thread it through the service and tests. Default and rounding rules are undecided. |

You are not graded on matching a hidden key. You are graded on a reason you can defend.
