# Demo 1.1: Mode Decision Walk-Through

Session 1: From Assistive AI to Agentic Development

## Goal

See that each Copilot surface (inline chat, Ask, Plan, Agent) fits a different request, and that the working tree proves what each one did.

## What You Need

- JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. No other API key.
- The companion repository, `build-ai-agents-companion`. Run the Setup commands from its root folder.
- The fixture `day1/demos/01-bounded-change-fixture/`, which is a copy of `sample-repo` (package `com.example.expensetracker`: the `Expense` record, the `Category` enum, `ExpenseRepository`, `InMemoryExpenseRepository`, and `ExpenseService` with `add`, `list` and `totalByCategory`). It is the same project you set up in Session 0. The prompts below name only these classes.

Copilot output varies between runs. Your evidence is the state of the working tree (`git status`, `git diff`) and the test result, not the exact wording Copilot gives you.

## Setup

About 5 minutes. Copy the fixture outside the course repository, so you can reset it and Git shows a clean baseline:

```bash
cp -R day1/demos/01-bounded-change-fixture ~/expense-tracker-demo
cd ~/expense-tracker-demo
echo "target/" > .gitignore
git init -q && git add -A && git commit -q -m "baseline"
mvn -q test
```

`mvn -q test` prints no test failures when all 6 tests pass. JDK 25 may print `Unsafe` warnings, which are not failures.

Then open `~/expense-tracker-demo` in VS Code and start a new chat session with the Copilot harness. If an old Local-harness session is open, start a new session and pick Copilot under Session Target, because the Local harness is deprecated and removed in February 2027. Keep the permission level at Manual.

Run the rest of the commands in a terminal inside `~/expense-tracker-demo`.

## Steps

### Round 1: Ask (understand, no changes)

Do:

1. Select Ask in the chat mode picker.
2. Send: `How does ExpenseService get its data, and which files would I need to change to total the expenses for a single month?`
3. In a terminal run `git status --short`.

Expect: the answer names `ExpenseRepository`, `InMemoryExpenseRepository`, and `ExpenseService`. The `git status` output is empty, because Ask is read-only.

What it means: Ask is how you decide what to do, before anything changes.

### Round 2: Inline chat (small local edit)

Do:

1. In `ExpenseService.java`, select the `for` loop inside `totalByCategory()`.
2. Open inline chat and send: `Rewrite this loop with a stream. Keep the behavior identical, including the EnumMap result.`
3. Review the inline diff and accept it. Then run `mvn -q test` and `git diff --stat`.
4. Reset with `git checkout -- .`.

Expect: one method changes in one file, and the tests still pass with no failures. Your rewrite may differ from someone else's. What matters is the size and location of the diff.

What it means: for a known, local change, an agent session is more machinery than the job needs.

### Round 3: Choose before you look

This round needs no Copilot. Read the three requests below and decide for yourself which surface fits each one: inline chat, Ask, Plan, Agent, or your own work. Write your choices down, then compare them with the answers.

1. Rename the local variable `totals` to `byCategory` in `totalByCategory()`.
2. Add monthly totals per category in the service, with tests.
3. Add login and permission checks before an expense can be saved.

Answers:

| Request | Best surface | Why |
| :--- | :--- | :--- |
| 1. Rename the local variable `totals` to `byCategory` in `totalByCategory()` | Inline chat (or just type it) | Known, local, one file |
| 2. Add monthly totals per category in the service, with tests | Plan, then Agent | The month boundaries are decisions to review first, and a verification command exists. You run this in Demo 1.2 |
| 3. Add login and permission checks before an expense can be saved | Your own work (Ask at most, to explore) | Authentication and security work stays with you |

Request 3 follows GitHub guidance to keep security and authentication work for yourself. Do not worry about the labels agent-only, collaborative and human-only here. They are taught later in the session.

What about Edit mode? It was deprecated in VS Code 1.110 and its hiding setting was removed in 1.126, so it is no longer available. Inline chat covers the known, local edit it used to cover, and Agent covers the rest.

## Takeaway

Choose the smallest surface that fits the request, and read the working tree to see what it really did.

## Notes

- If Copilot is unavailable, do Round 3 only.
- Reset the copy at any time, from inside `~/expense-tracker-demo`:

```bash
git checkout -- . && git clean -fdq
```
