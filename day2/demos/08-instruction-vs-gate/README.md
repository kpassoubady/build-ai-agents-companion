# Demo 8: An Instruction Asks for Tests, a Gate Fails the Pull Request

Day 2, Session 8 (Verification and Governance for Agent Changes). Instructor-led, 4 minutes on the Lean Path, 8 minutes for the full run of show. The live segment below adds about 3 minutes if you deliver it: skip it and present the required-check claim as inferred unless the block has the time. Slide: "Demo: Instruction versus Gate".

Goal: show that an instruction file cannot stop a broken change, that the command a GitHub Actions job runs exits non-zero on that same change, and that the workflow file is the part that, on GitHub, turns a failing test into a red required check. The first two are verified offline; the red required check is inferred offline and shown only by the live run.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This runbook |
| `run-demo.sh` | Runs the six steps on a temporary copy of `fixture/`. Nothing in `fixture/` changes |
| `check-workflow.py` | Parses a workflow with PyYAML and prints one line per gate property |
| `fixture/` | A Java 21 Maven project with one relaxed guard in `Expense.java`, a repository instruction file that asks for tests, and `.github/workflows/ci.yml` |

## Scope and Honesty Notes

The script runs offline. It does not run GitHub Actions, so it does not show a real required check. This table states what each claim rests on. Do not say more than the table does.

| Claim | Status | Evidence |
| :--- | :--- | :--- |
| `mvn -B test` exits 1 on the broken change and 0 after the fix | Verified locally | `run-demo.sh` steps 3 and 6 print both exit codes. It is the same command as the workflow's `run:` step, run on your machine, not on a GitHub runner |
| The workflow file has the gate properties (job `test`, no `paths:` or `if:`, `mvn -B test`) | Verified by YAML lint | `check-workflow.py` parses the file with PyYAML, steps 4 and 5. It does not run the file |
| A non-zero exit fails the step, the job goes red, and a required check on `test` blocks the merge button | Inferred, from GitHub's documentation | Not shown by the offline script. Shown only if you complete the live run below |
| A GitHub Actions run of this workflow on this fixture went red | Not verified by the authors | No run is recorded. The result table in the live run of show is empty until you fill it in |

The relaxed guard in `fixture/` stands in for an agent change that broke a rule. It is not Copilot output. The workflow uses `actions/checkout@v7` and `actions/setup-java@v6` with Temurin 21, the versions on the projects' README pages when the research was done. Check both before delivery.

VS Code agent hooks are in preview, and a command hook that times out proceeds, so it fails open. Use hooks for fast local feedback and treat the GitHub Actions required check as the merge gate. The demo does not run a hook.

## Lean Path (4 Minutes After the Predict, the Time the Slide Charges)

Use this path in class unless the block has about 4 spare minutes. The full run of show is 8 minutes, and the live segment adds about 3 on top. The Predict step (1 minute) runs on its own slide and is not counted here.

| Minutes | Run of show step | Say |
| :--- | :--- | :--- |
| 0 to 1 | Step 2: run `run-demo.sh`, read steps 1 and 2 as they print | Nothing read the instruction before the commit |
| 1 to 2 | Step 3: the red run | Verified: exit 1 here. Inferred: a required check blocks the merge |
| 2 to 3 | Step 4: the `paths:` break | One added line fails the gate check |
| 3 to 3.5 | Step 5: fix and rerun | Same command, exit 0 |
| 3.5 to 4 | Steps 6 and 7 as two sentences | Cloud agent workflows wait for approval. Actions is the merge gate |

Skipped on this path: pausing for questions between steps, and the whole Live Run of Show, which is instructor dry-run material until its result table is filled in. Present the required-check claim as inferred. Show "Predict: The Answer" at the end of the 4 minutes. The 4-minute figure is a course estimate: time `run-demo.sh` and your narration once in the pre-class dry run and record the result here.

## Pre-Class Dry Run (Instructor Checklist)

Do these the day before and write down the result. Items marked unverified are not confirmed by the course research.

1. Run `bash day2/demos/08-instruction-vs-gate/run-demo.sh` from the companion repository root and compare with "Run of Show". It needs JDK 21, Maven, Git, rsync, and python3 with PyYAML.
2. Live path. Do the preparation and the dry run in "Live Run of Show" below, and fill in its result table. Until you do, the claim that a required check blocks merge is inferred. The displayed check name (`test` or `CI / test`) is unverified.
3. If you assign the cloud agent a change in that repository, workflows do not run until a person with write access reads the diff and clicks Approve and run workflows. Practice the click once. Whether each later push needs a new approval is not stated in the documentation fetched by the research, so test it.
4. Confirm that rulesets or branch protection are enforceable on the delivery repository. Plan availability for private repositories is unverified. Open Settings, Rules and confirm that the ruleset shows Active.
5. Do not enable Agent Merge "Watch and fix" with auto-merge on the demo repository. It has no documented retry cap, and the lab relies on a retry limit of two that you enforce by counting.
6. Check `java -version`. The project pins `maven.compiler.release` to 21.

## Before Class

1. Terminal at the root of the companion repository.
2. The slide "The Merge Gate" is behind you. Learners have seen the diagram that contrasts an instruction with a gate.
3. `.github/copilot-instructions.md` from `fixture/` open in a second tab.

## Run of Show

1. Predict and commit (about 1 minute on the slide "Predict: Does the Commit Happen?"): "The instruction file says run the tests. A change that breaks a test is committed. Does the commit happen, and what does `mvn -B test` return?" Learners pick a letter and write one reason privately, then type the letter in chat on your count. Keep the answer slide hidden. Run the demo below, ask learners to compare the printed exit codes with their letter after step 3, and show "Predict: The Answer" when the demo ends. Its explanation covers the point of steps 3 and 7, so keep those two short.
2. Run the demo (2 minutes of output, then pause between steps). It prints six steps:

   ```bash
   bash day2/demos/08-instruction-vs-gate/run-demo.sh
   ```

   Step 1 prints the two-line instruction. Ask the room what enforces it. Step 2 commits the broken change and prints `git commit exit code: 0`. Point out that nothing read the instruction before the commit.
3. Read the red run (90 seconds). Step 3 prints one failure, `ExpenseTest.zeroAmountIsRejected`, `BUILD FAILURE`, and `mvn exit code: 1`. Say what you verified: this is the command the workflow runs, and it exits 1 here on your machine. Then say what you infer: an Actions step that gets this exit code fails, the job `test` goes red, and a required check on `test` blocks the merge button. The live run below is where you show it.
4. Read the workflow (90 seconds). Step 4 prints eight `ok` lines. Ask which one a careless agent edit could remove without anyone noticing. Step 5 adds one `paths:` line to a temporary copy of the workflow, prints the one-line diff, and reruns the check.

   Expected: one `FAIL` line, "No paths filter", and `check-workflow exit code: 1`. A path-filtered required check stays Pending and blocks merge, so the lab keeps the job free of filters. The check also flags an `if:` on the job, because a skipped required check counts as passing.
5. Fix and rerun (60 seconds). Step 6 restores the guard and prints `BUILD SUCCESS` and `mvn exit code: 0`. The same command now exits 0, which is what would let the job pass.
6. Connect it to cloud agent pull requests (60 seconds). Say: workflows do not run on a Copilot cloud agent pull request until a person with write access reads the diff and clicks Approve and run workflows. Until then a required check has no result and the pull request cannot merge.
7. Close (30 seconds). Hooks are local and in preview. Actions on GitHub is the authoritative merge gate. Lab 8.1 builds this gate.

## Live Run of Show (scratch repository, about 3 minutes in class)

Purpose: show the one link the offline script cannot, a real Actions run going red and the pull request being blocked. Status of this section: not yet run by the course authors. Every command below is a plan to dry-run, not a recorded result. Run it once the day before, fill in the result table, and only then tell learners that you saw it.

Before class (once, about 10 minutes). Requires `gh` signed in with permission to create a repository, and a repository where rulesets are enforceable (plan availability for private repositories is unverified):

```bash
SCRATCH=$(mktemp -d)/gate-demo
mkdir -p "$SCRATCH" && rsync -a --exclude target day2/demos/08-instruction-vs-gate/fixture/ "$SCRATCH/"
cd "$SCRATCH" && git init -q -b main
sed -i.bak 's/amount.signum() < 0/amount.signum() <= 0/' src/main/java/com/example/expensetracker/Expense.java
rm -f src/main/java/com/example/expensetracker/Expense.java.bak
git add -A && git commit -q -m "Baseline with the guard"
gh repo create gate-demo-scratch --private --source . --push
```

Then in the repository settings open Settings, Rules, Rulesets, add a branch ruleset on `main` that requires the status check named `test`, and set it to Active. If the picker offers no `test` check yet, push once and run the workflow so GitHub has seen the check name.

Run of show:

1. Create the broken change and the pull request (30 seconds, or do it before class and show the open pull request):

   ```bash
   git switch -q -c agent-change
   sed -i.bak 's/amount.signum() <= 0/amount.signum() < 0/' src/main/java/com/example/expensetracker/Expense.java
   rm -f src/main/java/com/example/expensetracker/Expense.java.bak
   git commit -qam "Agent change: relax the amount check" && git push -q -u origin agent-change
   gh pr create --base main --head agent-change --title "Agent change: relax the amount check" --body "Scratch demo"
   ```

2. Ask the room to predict: what will the merge box show? Then watch the run (60 to 90 seconds):

   ```bash
   RUN=$(gh run list --branch agent-change --limit 1 --json databaseId --jq '.[0].databaseId')
   gh run watch "$RUN" --exit-status; echo "gh run watch exit code: $?"
   ```

   Expected: the `test` job fails, and `gh run watch` exits non-zero.
3. Show the merge decision (30 seconds): open the pull request in the browser and read the check name and the merge box, then run:

   ```bash
   gh pr checks agent-change
   gh pr view agent-change --json mergeStateStatus,statusCheckRollup --jq '{mergeStateStatus, checks: [.statusCheckRollup[] | {name, conclusion}]}'
   ```

   Expected, if the ruleset is Active: `mergeStateStatus` is `BLOCKED` and the merge button is disabled.
4. Say what you saw and nothing more. If the run was waiting for approval (a cloud agent pull request, or a first-time contributor), say that no result is not a pass and click Approve and run workflows.

Result fields. Fill these in during the dry run and keep them in your copy of this README. Leave a field empty if you did not observe it.

| Field | Expected | Observed (fill in) |
| :--- | :--- | :--- |
| Date, repository URL, plan type | not applicable | |
| Run URL | an Actions run on `agent-change` | |
| `gh run watch --exit-status` exit code | non-zero | |
| Failing step | `Run mvn -B test` | |
| Check name displayed on the pull request | `test` or `CI / test (pull_request)`, unverified | |
| Ruleset status | Active | |
| `mergeStateStatus` | `BLOCKED` | |
| Merge button | disabled | |
| Screenshot saved as | `day2/demos/08-instruction-vs-gate/captured-run/` | |

Until the Observed column is filled in, the slide and this runbook claim only the verified rows of the table in Scope and Honesty Notes.

## What Learners Should Observe

- The instruction file and the commit never interact. The instruction is advice to the model.
- One command and one exit code decide whether the job passes.
- The workflow file is part of the gate, so a change to it is a change to the gate.
- A single added `paths:` line breaks the gate in a way the test suite cannot see.
- Which parts were verified here (exit code, YAML checks) and which are inferred (the required check blocks merge) until the live run is done.

## If Something Fails

- Maven cannot download dependencies: run once with network, or use a machine with a warm `~/.m2`. Without network, show steps 4 and 5 only and say that the build step was not run.
- `check-workflow.py` reports PyYAML is missing: run `pip install pyyaml`.
- `java` reports a version older than 21: install the pinned JDK 21.
- The optional live pull request shows no check: the workflow may be waiting for approval. Click Approve and run workflows, or confirm the file is on the default branch.

## Takeaway

An instruction asks for tests. A required check that runs on GitHub is what refuses the merge when they fail. The offline script verifies the exit code and the workflow text. The refusal itself is shown only by the live run.
