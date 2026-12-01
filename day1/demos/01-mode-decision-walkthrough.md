# Demo 1 - Mode Decision Walk-Through

Day 1 - Session 1: From Assistive AI to Agentic Development

Goal: Show that each Copilot surface (inline chat, Ask, Plan, Agent) fits a different request, and that the working tree proves what each one did.

Run: open `day1/demos/01-bounded-change-fixture/` in VS Code (copy it first, see Setup), then follow the rounds below. Time: about 4 minutes. Take-home practice: deck 01 no longer runs it live (it is linked from "The Mode Ladder" slide), so use it in a break, as an optional live extra, or as learner practice.

Requires: JDK 21, Maven, VS Code with GitHub Copilot signed in. No other API key.

## Format Note

The course demo standards are written for scripts that print evidence (Python, Node.js, a Java `main`). This demo is an instructor live demo in VS Code with Copilot, so the runnable artifact is the Java fixture and the evidence is produced by Copilot and Git, not by a script. The runbook replaces the script header with Goal, Run, and Requires lines, keeps the single observable goal and the final Takeaway line, and uses no interactive stdin. Output varies between model runs, so the evidence is the state of the working tree (`git status`, `git diff`) and the test result, not exact Copilot wording.

## Setup (Before Class, 5 Minutes)

Copy the fixture outside the course repository so the instructor can reset it and Git shows a clean baseline.

```bash
cp -R day1/demos/01-bounded-change-fixture ~/expense-tracker-demo
cd ~/expense-tracker-demo
echo "target/" > .gitignore
git init -q && git add -A && git commit -q -m "baseline"
mvn -q test
```

`mvn -q test` prints no test failures when all 6 tests pass (JDK 25 may print `Unsafe` warnings; they are not failures). Open the folder in VS Code and start a new chat session with the Copilot harness. If an old Local-harness session is open, start a new session and pick Copilot under Session Target, because the Local harness is deprecated and removed in February 2027. Keep the permission level at Manual.

The fixture is a copy of the canonical companion `sample-repo` (package `com.example.expensetracker`: `Expense` record, `Category` enum, `ExpenseRepository`, `InMemoryExpenseRepository`, `ExpenseService` with `add`, `list`, and `totalByCategory`), the repository learners set up in Session 0. The prompts below name only these classes.

## Round 1: Ask (Understand, No Changes)

1. Select Ask in the chat mode picker.
2. Send: `How does ExpenseService get its data, and which files would I need to change to total the expenses for a single month?`
3. In a terminal run `git status --short`.

Observe: the answer names `ExpenseRepository`, `InMemoryExpenseRepository`, and `ExpenseService`. The `git status` output is empty, because Ask is read-only.

Say: Ask is how you decide what to do, before anything changes.

## Round 2: Inline Chat (Small Local Edit)

1. In `ExpenseService.java`, select the `for` loop inside `totalByCategory()`.
2. Open inline chat and send: `Rewrite this loop with a stream. Keep the behavior identical, including the EnumMap result.`
3. Review the inline diff, accept it, then run `mvn -q test` and `git diff --stat`.

Observe: one method changes in one file, and the tests still pass with no failures. Reset with `git checkout -- .`.

Say: for a known, local change, an agent session is more machinery than the job needs.

## Round 3: Commit Before You Reveal

Show the three requests below with no labels. Ask each learner to pick a surface for each (private choice, 60 seconds), then reveal.

| Request | Best surface | Why |
| :--- | :--- | :--- |
| Rename the local variable `totals` to `byCategory` in `totalByCategory()` | Inline chat (or just type it) | Known, local, one file |
| Add monthly totals per category in the service, with tests | Plan, then Agent | The month boundaries are decisions to review first, and a verification command exists; run in Demo 2 |
| Add login and permission checks before an expense can be saved | Your own work (Ask at most, to explore) | Authentication and security work stays with you |

The delegation labels (agent-only, collaborative, human-only) are taught later in the session, so do not use them here. The request about authentication follows GitHub guidance to keep security and authentication work for yourself.

If a learner asks about Edit mode: it was deprecated in VS Code 1.110 and its hiding setting was removed in 1.126, so it is no longer available. Inline chat covers the known, local edit it used to cover, and Agent covers the rest.

## Fallbacks

If Copilot is unavailable, show the three rounds from the slide table and run Round 3 only. If inline chat produces a different rewrite than expected, that is fine: the point is the size and location of the diff.

## Reset

```bash
git checkout -- . && git clean -fdq
```

Takeaway: choose the smallest surface that fits the request, and read the working tree to see what it really did.
