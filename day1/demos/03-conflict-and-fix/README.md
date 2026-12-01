# Demo 2: A Contradiction Between Two Files, Fixed by Deleting

Day 1, Session 3 (Durable Context and Guardrails with AGENTS.md). Instructor runbook, about 6 minutes inside the 40 minute Concept and Demo block. Run it after Demo 1.

## Goal

Show that AGENTS.md and `.github/copilot-instructions.md` are combined without a general precedence order in VS Code, so a contradiction must be removed by deleting one side.

## Slide and Outline Alignment

Matches the slides "Combined, Not Ranked", "Which Rule Wins?", and "Demo: Contradiction and Fix by Deleting". The outline line is "Show that Copilot combines both files without ranking them, so contradictions must be deleted." The claim is scoped to the VS Code Copilot harness. GitHub.com surfaces and agents.md describe different precedence rules.

## Files

| File | Purpose |
| :--- | :--- |
| `fixtures/AGENTS.md` | Says to start test method names with `test`. |
| `fixtures/.github/copilot-instructions.md` | Says to name test methods as descriptive camelCase sentences, to use JUnit 5 assertions, and forbids new dependencies. |
| `03-conflict-scan.java` | Runnable Java scan that locates the contradiction. Checks build tools, dependencies, and test naming. Reports, never picks a winner. |

The contradiction (test naming) is deliberately not the one in Lab 3.1 (a dependency conflict), so the lab stays a discovery task.

## Before Class

1. Make a scratch copy with its own git history, with the fixtures committed, so you can reset between runs:

```bash
cp -R ../build-ai-agents-companion/sample-repo ~/demo-conflict && cd ~/demo-conflict
git init -q && git add -A && git commit -q -m baseline
cp <primary-repo>/day1/demos/03-conflict-and-fix/fixtures/AGENTS.md .
mkdir -p .github && cp <primary-repo>/day1/demos/03-conflict-and-fix/fixtures/.github/copilot-instructions.md .github/
git add -A && git commit -q -m "fixtures with conflict"
```

2. Open `~/demo-conflict` in VS Code in the Copilot harness. Open Chat: Open Customizations and confirm both files are listed under Instructions.

## Run of Show

1. Show the two files side by side. Ask each person to find the conflict silently before anyone speaks (1 min).
2. From the primary repo root, run the scan and point at the located line (30 s):

```bash
java day1/demos/03-conflict-and-fix/03-conflict-scan.java ~/demo-conflict
```

3. In agent mode, send this request and review the diff (2 min):

```text
Add a JUnit 5 test to ExpenseServiceTest that checks totalByCategory when one expense is in FOOD
and one is in TRANSPORT. Keep the change small and run mvn -q test.
```

4. Record what happened: does the new test method name start with `test`, or does it read as a descriptive sentence? Say that either outcome is valid. Another run may differ, because the two rules compete (30 s).
5. Reset the experiment: `git reset --hard -q && git clean -fdq` in the scratch folder.
6. Delete the test naming line from `AGENTS.md`. The instructions file keeps the naming rule, so the rule has one home. Run the scan again and show that it is clean (1 min).
7. Start a fresh chat, send the same request, and show that the new test name follows the one remaining rule. Run `mvn -q test` (1 min).

## What Learners Should Observe

- The scan names the exact AGENTS.md line and the instructions line it contradicts.
- Before the fix, the request is answered under two competing rules. The model output is not guaranteed, so treat the scan as the deterministic evidence.
- After the fix, the scan is clean and the diff follows the single remaining rule.

## Instructor Talking Points

- VS Code docs say Copilot combines applicable instructions and define no general precedence order. Do not teach "the instructions file wins" or "AGENTS.md wins".
- Deleting beats rewording. A reworded duplicate is still a second home for the same rule.
- Scope the claim. On GitHub.com Chat, instruction types are ranked, and GitHub Docs and agents.md say the nearest AGENTS.md takes precedence. The docs do not reconcile these, so the safe rule everywhere is no contradictions.
- One correct behavior in step 7 is not proof. The scan and a repository check are the evidence, because instructions are not enforcement.

## Failure Recovery

| Symptom | Recovery |
| :--- | :--- |
| Step 3 follows one rule cleanly | Say so. That is one possible outcome of two competing rules. Rely on the scan, and rerun once if time allows. |
| Copilot unavailable | Run steps 2 and 6 only. They are fully deterministic. |
| Reset leaves stray files | Run `git status` and delete anything the agent added. The fixtures are committed, so they survive. |

## Takeaway

When two always-on files give different answers, the model receives both, so the repair is to delete one side and give each rule exactly one home.

## Adaptation From the Python-Oriented Demo Standards

This demo uses the Java single-file source launch with no `package demos`, a `03-` prefix in place of `demo-`, and run commands relative to the primary repository root, because the files live there at the instructor's direction. The scan is a deterministic helper. The mechanism being taught, Copilot combining both files, is exercised live in VS Code and cannot be reproduced offline, so the runbook states that its output varies.
