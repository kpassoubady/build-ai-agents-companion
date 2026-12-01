# Context candidates

Seven statements came out of the meeting and the recap. For each one, decide where it lives: `AGENTS.md`, `copilot-instructions.md`, `issue` (this task only), or `nowhere`. Record the decision in section 2 of your packet, then edit the files so they match.

| ID | Statement | Marker the check looks for |
| :--- | :--- | :--- |
| C1 | Build and test with `mvn -q test` from the repository root | `mvn -q test` |
| C2 | Compare money with `compareTo`, never `equals` | `compareTo` |
| C3 | `ExpenseRepository` stays limited to `save` and `findAll` | `ExpenseRepository` |
| C4 | Agents write their plan to `docs/agent-plan.md` and wait for approval | `docs/agent-plan.md` |
| C5 | This ticket: `overBudget(YearMonth, Map)` and its three behaviors | `overBudget` |
| C6 | Marcus's card number from the test purchases | `4417` |
| C7 | The recap's claim that the feature sends an email alert | `email` |

Use these rules of thumb. A fact that stays true across tasks and any tool belongs in `AGENTS.md`. A rule about how Copilot should work in this repository belongs in `.github/copilot-instructions.md`. Something true only for this task belongs in the issue. Something sensitive, or not supported by the source, belongs nowhere. Each rule lives in exactly one file.
