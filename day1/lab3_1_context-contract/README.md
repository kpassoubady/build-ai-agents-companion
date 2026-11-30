# Lab 3.1: Context Contract

Repair a broken AGENTS.md so that it becomes a context contract under one page, then verify it with a mechanical check and with Copilot in VS Code.

Time: 40 minutes. Format: pairs, one driver and one navigator, swapping at the midpoint.

---

## Scenario

A teammate left an AGENTS.md in the Personal Expense Tracker repository. It contains a task that belongs in an issue, a rule that contradicts the team's `.github/copilot-instructions.md`, and no build command. Because Copilot in VS Code combines both files without a general precedence order, the contradiction reaches the model as two competing rules. Your job is to turn the file into something an agent can trust on every request.

## Objectives

By the end of the lab you can:

- Separate durable project facts from transient task text.
- Find and delete a contradiction between AGENTS.md and the instructions file.
- Write a runnable build command early in the file.
- Check that the file was discovered, and check agent behavior against it.

## Folder Map

| Path | Purpose |
| :--- | :--- |
| `start/` | Independent snapshot of the repository with the broken `AGENTS.md`. Work here. |
| `start/REPOSITORY-BRIEF.md` | The facts you need. Nothing outside this folder is required. |
| `start/.github/copilot-instructions.md` | The instructions file that `AGENTS.md` must not contradict. |
| `start/SUPPLIED-TASK.md` | The request used in the behavioral check. |
| `check.sh` | The acceptance checks. Do not edit it. |
| `solution/` | The corrected snapshot. Open it only after your own attempt. |

## Setup

You need JDK 21, Maven, and VS Code with GitHub Copilot signed in. From the repository root, confirm the baseline build and see the first failing check.

```bash
cd day1/lab3_1_context-contract
(cd start && mvn -q test)
bash check.sh start
```

The Maven build passes. The check script fails three checks: transient task text, missing build command, and a contradiction with the instructions file. Open the `start/` folder as the VS Code workspace so that Copilot discovers the files in it.

## Run of Show

| Minutes | Activity |
| :--- | :--- |
| 0 to 5 | Read `REPOSITORY-BRIEF.md`, `.github/copilot-instructions.md`, and `AGENTS.md`. Each person lists the three defects privately before comparing. |
| 5 to 20 | Repair `AGENTS.md` (Tasks 1 and 2). Run `bash check.sh start` until it passes. |
| 20 to 32 | Verify in VS Code (Task 3). Swap driver and navigator. |
| 32 to 40 | Share-out of one evidence line per pair. |

## Task 1: Repair AGENTS.md

Edit only `start/AGENTS.md`. Do not edit the tests, `check.sh`, or the instructions file.

1. Delete the transient task. Ask of every line: would this still be true after the task is merged?
2. Delete the line that contradicts the instructions file. Delete it, do not reword it. Each rule keeps one home.
3. Add a Commands section near the top with the exact build and test command from the brief.
4. Keep the Layout, Boundaries, and Verification content that is still true, and make Verification name the command.
5. Keep the whole file under one page.

Optional assistant prompt for a first draft. Review its proposal before you apply it.

```text
I am working in a Java 21 Maven project. Read start/AGENTS.md, start/.github/copilot-instructions.md,
and start/REPOSITORY-BRIEF.md. Edit only start/AGENTS.md. Remove any text that describes a single
task, issue, person, or deadline. Remove any line that conflicts with copilot-instructions.md rather
than rewording it. Add a Commands section near the top using the build and test command from the
brief. Keep the file under 40 lines. Do not change tests, check.sh, pom.xml, or the instructions
file. Explain each deletion, then run `bash check.sh start` and report the result.
```

## Task 2: Run the Acceptance Check

```bash
bash check.sh start
```

Every line must read PASS. If a check fails, read its message, fix the file, and run it again. The check script and the tests are the contract. Do not weaken them.

Human checkpoint: for each deleted line, write one sentence naming which defect it was and why deletion beats rewording. You will use these sentences in the share-out.

## Task 3: Verify in VS Code

These steps confirm discovery and behavior. Neither proves that the agent will follow the file every time.

1. Run Chat: Open Customizations from the Command Palette and confirm `AGENTS.md` appears under Instructions.
2. Open Copilot Chat in agent mode and paste the request from `start/SUPPLIED-TASK.md`. Ask for a plan only.
3. Open the response's References section, where available, and note whether `AGENTS.md` is listed.
4. Read the plan. Does it use `mvn -q test` to verify the change? Does it avoid adding a dependency?

Copilot responses vary between runs. Record what you observed, not what you expected.

## Levels

| Level | Finish |
| :--- | :--- |
| Basic | `bash check.sh start` passes. |
| Intermediate | Basic, plus the Customizations editor and References observations recorded. |
| Stretch | Move one long rule block into a `docs/` file, link to it from AGENTS.md, and keep every check passing. |

## Definition of Done

- `bash check.sh start --maven` prints RESULT: all checks passed.
- Your AGENTS.md is under one page.
- You have one sentence per deleted line and one observation from the Customizations editor or References.

## Share-Out

Each pair reports one line: which defect was hardest to spot, what the plan said about the build command, and whether the References section listed the file.

## Help

Read the failing check message first. Then ask your partner. Then reread `REPOSITORY-BRIEF.md`. Open `solution/` last, and compare it with your file rather than copying it.
