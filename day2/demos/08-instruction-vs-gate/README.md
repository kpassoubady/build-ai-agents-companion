# Demo 8: An Instruction Asks for Tests, a Gate Fails the Pull Request

Session 8: Verification and Governance for Agent Changes

## Goal

See that an instruction file cannot stop a broken change, that the command a GitHub Actions job runs exits non-zero on that same change, and that the workflow file is the part that, on GitHub, turns a failing test into a red required check.

You verify the first two on your own machine. The red required check is only inferred offline. You see it only if you do the optional live run in Step 7.

## What You Need

- JDK 21, Maven, Git, rsync, and python3 with PyYAML. No API key and no Copilot session.
- Network for Maven, or a warm `~/.m2` cache.
- The companion repository, `build-ai-agents-companion`. Run every command from its root folder.
- For the optional live run only: the GitHub CLI (`gh`) signed in with permission to create a repository, and a repository where rulesets are enforceable. Plan availability for private repositories is unverified.

## Files

All paths are relative to the companion repository root.

| File | Use |
| :--- | :--- |
| `day2/demos/08-instruction-vs-gate/README.md` | This walkthrough |
| `day2/demos/08-instruction-vs-gate/run-demo.sh` | Runs the six steps on a temporary copy of `fixture/`. Nothing in `fixture/` changes |
| `day2/demos/08-instruction-vs-gate/check-workflow.py` | Parses a workflow with PyYAML and prints one line per gate property |
| `day2/demos/08-instruction-vs-gate/fixture/` | A Java 21 Maven project with one relaxed guard in `Expense.java`, a repository instruction file (`.github/copilot-instructions.md`) that asks for tests, and `.github/workflows/ci.yml` |

The relaxed guard in `fixture/` stands in for an agent change that broke a rule. It is not Copilot output.

## What Is Verified and What Is Inferred

The script runs offline. It does not run GitHub Actions, so it does not show a real required check. This table states what each claim rests on.

| Claim | Status | Evidence |
| :--- | :--- | :--- |
| `mvn -B test` exits 1 on the broken change and 0 after the fix | Verified locally | `run-demo.sh` steps 3 and 6 print both exit codes. It is the same command as the workflow's `run:` step, run on your machine, not on a GitHub runner |
| The workflow file has the gate properties (job `test`, no `paths:` or `if:`, `mvn -B test`) | Verified by YAML lint | `check-workflow.py` parses the file with PyYAML, steps 4 and 5. It does not run the file |
| A non-zero exit fails the step, the job goes red, and a required check on `test` blocks the merge button | Inferred, from GitHub's documentation | Not shown by the offline script. Shown only if you complete the optional live run |
| A GitHub Actions run of this workflow on this fixture went red | Not verified by the course authors | No run is recorded |

## Setup

About 1 minute. Check your Java version from the companion repository root:

```bash
java -version
```

It must report 21. The project pins `maven.compiler.release` to 21.

You do not need to copy anything. The script works on a temporary copy of `fixture/` and deletes it when it finishes.

## Steps

The script is named `run-demo.sh` and prints six numbered sections. This guide calls them "script step N" to keep them apart from the Steps below.

### Step 1: Predict

Do: before you run anything, read `day2/demos/08-instruction-vs-gate/fixture/.github/copilot-instructions.md`. It tells the model to run the tests and to make sure they pass. Then write down your answer to this question: a change that breaks a test is committed. Does the commit happen, and what does `mvn -B test` return?

Expect: nothing yet. You compare your answer with the output in Step 3.

### Step 2: Run the demo and read script steps 1 and 2

Do:

```bash
bash day2/demos/08-instruction-vs-gate/run-demo.sh
```

The script runs straight through. Scroll back to the top and read it one section at a time.

Expect:

- Script step 1 prints the two-line instruction: run `mvn -B test` before you finish, and all tests must pass before you say the work is done. Ask yourself what enforces it.
- Script step 2 commits the broken change and prints `git commit exit code: 0`. Nothing read the instruction before the commit. It is advice to the model.

### Step 3: Read the red run

Do: read script step 3.

Expect: one failure, `ExpenseTest.zeroAmountIsRejected`, then `BUILD FAILURE` and `mvn exit code: 1`. Compare this with your prediction from Step 1.

What this means:

- Verified: this is the command the workflow runs, and it exits 1 here on your machine.
- Inferred: an Actions step that gets this exit code fails, the job `test` goes red, and a required check on `test` blocks the merge button. The optional live run in Step 7 is where you can see it.

### Step 4: Read the workflow check

Do: read script step 4. It runs `check-workflow.py` against the fixture workflow, `fixture/.github/workflows/ci.yml`.

Expect: eight lines, all `ok`:

- Runs on pull_request
- Job id is test
- `actions/checkout@v7`
- `actions/setup-java@v6`, Temurin 21
- Runs `mvn -B test`
- No paths filter
- No if condition on the job
- Least privilege token

Ask yourself which one a careless agent edit could remove without anyone noticing.

### Step 5: Weaken the gate with one added line

Do: read script step 5. It adds one `paths:` line to a temporary copy of the workflow, prints the one-line diff, and reruns the check.

Expect: the diff shows `paths: ["src/main/**"]` added after the `branches: [main]` line. The check then prints one `FAIL` line, "No paths filter", and `check-workflow exit code: 1`. That `FAIL` is the expected result.

Why it matters: a path-filtered required check stays Pending and blocks merge, so the lab keeps the job free of filters. The check also flags an `if:` on the job, because a skipped required check counts as passing. A single added line breaks the gate in a way the test suite cannot see.

### Step 6: Fix and rerun

Do: read script step 6. It restores the guard and runs the same command again.

Expect: `BUILD SUCCESS` and `mvn exit code: 0`. The same command that exited 1 now exits 0, which is what would let the job pass. The script itself exits 0 only when the broken run failed and the fixed run passed.

Two points to connect to the rest of the session:

- Workflows do not run on a Copilot cloud agent pull request until a person with write access reads the diff and clicks Approve and run workflows. Until then a required check has no result and the pull request cannot merge. No result is not a pass.
- Hooks are local and in preview. Actions on GitHub is the authoritative merge gate. Lab 8.1 (`day2/lab8_1_evidence-before-confidence`) builds this gate.

### Step 7 (optional): Run the gate on GitHub

This step shows the one link the offline script cannot: a real Actions run going red and the pull request being blocked. The course authors have not run it, so every command below is a plan and not a recorded result. Do it in your own scratch repository, not in the course repository. Skip it if you cannot create a repository.

Prepare (about 10 minutes, once). Run this from the companion repository root:

```bash
SCRATCH=$(mktemp -d)/gate-demo
mkdir -p "$SCRATCH" && rsync -a --exclude target day2/demos/08-instruction-vs-gate/fixture/ "$SCRATCH/"
cd "$SCRATCH" && git init -q -b main
sed -i.bak 's/amount.signum() < 0/amount.signum() <= 0/' src/main/java/com/example/expensetracker/Expense.java
rm -f src/main/java/com/example/expensetracker/Expense.java.bak
git add -A && git commit -q -m "Baseline with the guard"
gh repo create gate-demo-scratch --private --source . --push
```

Then in the new repository open Settings, Rules, Rulesets. Add a branch ruleset on `main` that requires the status check named `test`, and set it to Active. If the picker offers no `test` check yet, push once and run the workflow so GitHub has seen the check name.

Do:

1. Create the broken change and the pull request:

   ```bash
   git switch -q -c agent-change
   sed -i.bak 's/amount.signum() <= 0/amount.signum() < 0/' src/main/java/com/example/expensetracker/Expense.java
   rm -f src/main/java/com/example/expensetracker/Expense.java.bak
   git commit -qam "Agent change: relax the amount check" && git push -q -u origin agent-change
   gh pr create --base main --head agent-change --title "Agent change: relax the amount check" --body "Scratch demo"
   ```

2. Predict what the merge box will show, then watch the run (60 to 90 seconds):

   ```bash
   RUN=$(gh run list --branch agent-change --limit 1 --json databaseId --jq '.[0].databaseId')
   gh run watch "$RUN" --exit-status; echo "gh run watch exit code: $?"
   ```

3. Open the pull request in the browser and read the check name and the merge box, then run:

   ```bash
   gh pr checks agent-change
   gh pr view agent-change --json mergeStateStatus,statusCheckRollup --jq '{mergeStateStatus, checks: [.statusCheckRollup[] | {name, conclusion}]}'
   ```

Expect, and record only what you actually observe:

| What to check | Expected |
| :--- | :--- |
| `gh run watch --exit-status` exit code | non-zero |
| Failing step | `Run mvn -B test` |
| Check name shown on the pull request | `test` or `CI / test (pull_request)`. The exact display is unverified |
| Ruleset status | Active |
| `mergeStateStatus` | `BLOCKED` |
| Merge button | disabled |

If the run is waiting for approval, no result is not a pass. Click Approve and run workflows. If the pull request shows no check at all, the workflow may be waiting for approval, or the workflow file may not be on the default branch.

## Takeaway

An instruction asks for tests. A required check that runs on GitHub is what refuses the merge when they fail. The offline script verifies the exit code and the workflow text. The refusal itself is shown only by the live run.

- The instruction file and the commit never interact. The instruction is advice to the model.
- One command and one exit code decide whether the job passes.
- The workflow file is part of the gate, so a change to it is a change to the gate.

## Notes

- Maven cannot download dependencies: run once with network, or use a machine with a warm `~/.m2`. Without network, read script steps 4 and 5 only and treat the build step as not run.
- `check-workflow.py` reports that PyYAML is missing: run `pip install pyyaml`.
- `java` reports a version older than 21: install JDK 21.
- You can run the workflow check alone: `python3 day2/demos/08-instruction-vs-gate/check-workflow.py [path/to/ci.yml]`. With no path it checks the fixture workflow.
- VS Code agent hooks are in preview, and a command hook that times out proceeds, so it fails open. Use hooks for fast local feedback and treat the GitHub Actions required check as the merge gate. This demo does not run a hook.
- The workflow uses `actions/checkout@v7` and `actions/setup-java@v6` with Temurin 21, the versions on the projects' README pages when the course research was done. Check those pages if you reuse the workflow later.
- For cloud agent pull requests, whether each later push needs a new approval is not stated in the documentation the course research fetched. Test it before you rely on it.
- Do not enable Agent Merge "Watch and fix" with auto-merge on a repository you use for this lab. It has no documented retry cap, and the lab relies on a retry limit of two that you enforce by counting.
- Delete the scratch repository when you finish the live run.
