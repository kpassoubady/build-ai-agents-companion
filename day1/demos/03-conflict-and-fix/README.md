# A Contradiction Between Two Files, Fixed by Deleting

Session 3: Durable Context and Guardrails with AGENTS.md. About 8 minutes. Do the AGENTS.md demo (`day1/demos/03-build-agents-md/`) first.

## Goal

See that AGENTS.md and `.github/copilot-instructions.md` are combined without a general precedence order in VS Code, so a contradiction must be removed by deleting one side.

This claim is scoped to the VS Code Copilot harness. GitHub.com surfaces and agents.md describe different precedence rules.

## What You Need

- JDK 21 and Maven on your PATH.
- VS Code with GitHub Copilot signed in and agent mode working, in the Copilot harness.
- A terminal opened at the root of the `build-ai-agents-companion` repository. All commands below run from there.

Files in this folder (`day1/demos/03-conflict-and-fix/`):

| File | Purpose |
| :--- | :--- |
| `fixtures/AGENTS.md` | Says to start test method names with `test`. |
| `fixtures/.github/copilot-instructions.md` | Says to name test methods as descriptive camelCase sentences, to use JUnit 5 assertions, and forbids new dependencies. |
| `03-conflict-scan.java` | Runnable Java scan that locates the contradiction. Checks build tools, dependencies, and test naming. Reports, never picks a winner. |

The contradiction here (test naming) is deliberately not the one in Lab 3.1 (a dependency conflict, in `day1/lab3_1_context-contract`), so the lab stays a discovery task.

## Setup

Make a scratch copy of the sample with its own git history, then add the fixtures and commit them so you can reset between runs. Do not edit the files under `fixtures/` directly.

```bash
cp -R sample-repo ~/demo-conflict
git -C ~/demo-conflict init -q
git -C ~/demo-conflict add -A
git -C ~/demo-conflict commit -q -m baseline
cp day1/demos/03-conflict-and-fix/fixtures/AGENTS.md ~/demo-conflict/
mkdir -p ~/demo-conflict/.github
cp day1/demos/03-conflict-and-fix/fixtures/.github/copilot-instructions.md ~/demo-conflict/.github/
git -C ~/demo-conflict add -A
git -C ~/demo-conflict commit -q -m "fixtures with conflict"
```

Then open `~/demo-conflict` in VS Code in the Copilot harness. Run **Chat: Open Customizations** and confirm both files are listed under Instructions.

## Steps

### 1. Find the conflict yourself

Open `~/demo-conflict/AGENTS.md` and `~/demo-conflict/.github/copilot-instructions.md` side by side and try to spot the conflict before you run anything. About 1 minute.

### 2. Run the scan

From the companion repository root:

```bash
java day1/demos/03-conflict-and-fix/03-conflict-scan.java ~/demo-conflict
```

Expect: one `CONFLICT test naming` line that quotes the AGENTS.md line (line 13, start test names with `test`) and the instructions line it contradicts (line 5, descriptive camelCase sentences). The takeaway reports 1 contradiction, and the scan exits with a failure code.

What it means: the scan locates the exact lines. It does not pick a winner, because VS Code defines no general precedence between the two files.

### 3. Ask Copilot for a change

In agent mode, send this request and review the diff:

```text
Add a JUnit 5 test to ExpenseServiceTest that checks totalByCategory when one expense is in FOOD
and one is in TRANSPORT. Keep the change small and run mvn -q test.
```

### 4. Record what happened

Look at the new test method name. Does it start with `test`, or does it read as a descriptive sentence? Either outcome is valid. Another run may differ, because the two rules compete.

### 5. Reset the experiment

```bash
git -C ~/demo-conflict reset --hard -q
git -C ~/demo-conflict clean -fdq
```

Expect: the agent's changes are gone and the committed fixtures remain.

### 6. Fix it by deleting

Delete the test naming line from `~/demo-conflict/AGENTS.md`. The instructions file keeps the naming rule, so the rule now has one home. Run the scan again:

```bash
java day1/demos/03-conflict-and-fix/03-conflict-scan.java ~/demo-conflict
```

Expect: "No contradictions found." and the takeaway that each rule now has one home.

### 7. Repeat the request in a fresh chat

Start a fresh chat and send the same request from step 3. Then run `mvn -q test` in `~/demo-conflict`.

Expect: the new test name follows the one remaining rule (a descriptive camelCase sentence), and `mvn -q test` prints nothing and exits 0.

## Takeaway

When two always-on files give different answers, the model receives both, so the repair is to delete one side and give each rule exactly one home.

## Troubleshooting

| Symptom | What to do |
| :--- | :--- |
| Step 3 follows one rule cleanly | That is one possible outcome of two competing rules. Rely on the scan, and rerun once if you have time. |
| Copilot unavailable | Do steps 2 and 6 only. They are fully deterministic. |
| Reset leaves stray files | Run `git -C ~/demo-conflict status` and delete anything the agent added. The fixtures are committed, so they survive. |

## Notes

- VS Code docs say Copilot combines applicable instructions and define no general precedence order. Do not conclude that "the instructions file wins" or "AGENTS.md wins".
- Deleting beats rewording. A reworded duplicate is still a second home for the same rule.
- Scope the claim. On GitHub.com Chat, instruction types are ranked, and GitHub Docs and agents.md say the nearest AGENTS.md takes precedence. The docs do not reconcile these, so the safe rule everywhere is no contradictions.
- Model output varies between runs, so the scan is the deterministic evidence. One correct behavior in step 7 is not proof. The scan and a repository check are the evidence, because instructions are not enforcement.
