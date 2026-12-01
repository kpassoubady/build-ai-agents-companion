# Demo 1: Decompose a Broad Feature into Agent-Sized Slices

Day 1, Session 5 (Designing Work and Issues for Agents). Instructor-led, about 8 minutes. Slide: "Demo: Slice a Broad Feature".

Goal: take one broad request, show why it fails as a single agent task, then slice it so that each slice has bounded scope, explicit dependencies, a testable outcome and a recovery path, and decide for each slice whether it is agent-only, human-only or collaborative.

## Adaptation Note

The course demo standards are written for Python and for the `demos` Java package run through Maven. This demo uses the Java 21 single-file source launcher (`java File.java`), so it has no package declaration and no build step. The folder lives in the primary repository under `day1/demos/` as the course request specified, not in the companion repository.

`SlicePlan.java` is an illustration written by the course authors. It checks a plan file; it is not Copilot output and not a GitHub feature. The limit of 4 files per agent slice is a course heuristic, because no GitHub source in the research gives a recommended issue size or file count. The rule that a dependent slice waits until the earlier pull request is merged is a course inference. The reason is that the agent reads the issue at assignment and does not see later issue comments.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This runbook |
| `SlicePlan.java` | Parses a plan, validates every slice, orders slices into assignment waves, optionally runs each outcome command |
| `slices-too-broad.txt` | The whole feature pasted as one agent slice. The tool rejects it |
| `slices-spending-limits.txt` | Four slices with owners, dependencies, commands and recovery paths. The tool accepts it |

## Pre-Class Dry Run (Instructor Checklist)

Do these the day before and write down the result. Items marked unverified are not confirmed by the course research.

1. Confirm the delivery account can assign Copilot to an issue in the live GitHub UI. GitHub announced a new connected Copilot cloud experience on 28 October 2026, and the issue-assignment documentation page was still labelled public preview when the research was done. Record the exact click path you will show.
2. Run the cloud agent once on a scratch copy of the sample repository with an issue that needs `mvn -q test`. Read the pull request for a firewall warning. Whether Maven Central is on the default allowlist is unverified, because the documentation says Java registries are covered but names no host.
3. If the agent cannot download dependencies, check how the setup steps workflow installs Java 21. The documentation example for `copilot-setup-steps.yml` uses Node, and pinning `actions/setup-java` for Java 21 is unverified.
4. Run `mvn -q test` in the lab 5.1 `start/` folder and confirm it passes with 6 tests.
5. Run every command in "Run of Show" below once and compare with the expected output.
6. Check `java -version`. The project pins `maven.compiler.release` to 21, and any JDK from 21 upward builds it.

Nothing in the demo or the lab depends on items 2 and 3, because every command runs locally.

## Before Class

1. Terminal at the root of the `build-ai-agents` repository with the companion repository as its sibling directory.
2. Copilot Chat open in VS Code, plan or agent mode, with the lab 5.1 `start/` folder as the workspace.
3. The slide "Slice the Work" is behind you. Learners have seen the four slice properties and the three owner types.

## Run of Show

1. State the broad request (30 seconds): "Add spending limits per category, with overspend alerts, a report and saving between runs."
2. Reject the single slice (90 seconds). Run:

   ```bash
   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-too-broad.txt
   ```

   Expected: `REJECTED, 3 finding(s)`. Read the findings aloud: nine files in one task, an outcome that is not a command, and no recovery path. Ask the room which of the three would hurt the reviewer most.
3. Slice it live (2 minutes). In Copilot Chat send:

   ```text
   Read src/main/java/com/example/expensetracker/ExpenseService.java. Do not edit any file. Break this request into
   slices that each fit one pull request: "Add spending limits per category, with overspend alerts, a report and
   saving between runs". For each slice give an owner (agent-only, human-only or collaborative), the slices it depends
   on, the files it changes, one command that proves it, and what to do if the pull request goes wrong.
   ```

   Compare the answer with `slices-spending-limits.txt`. Output varies between runs. Point at what the answer got right and at any slice that has no command or no recovery path. Do not accept it unread.
4. Run the prepared plan (90 seconds):

   ```bash
   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-spending-limits.txt
   ```

   Expected: `ACCEPTED`, with Wave 1 holding S1 and S2, Wave 2 holding S3 and Wave 3 holding S4. Walk the owners: S1 is agent-only because a record with validation is small and checkable. S2 is human-only because a product owner decides the threshold. S4 is collaborative because the agent drafts wording and a person edits it and pushes the commit.
5. Show that the outcomes are testable (90 seconds):

   ```bash
   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-spending-limits.txt --repo ../build-ai-agents-companion/day1/lab5_1_issue-refactoring-clinic/start --run
   ```

   Expected: three outcome commands report `red before the work, as expected`, because the test classes do not exist yet. A command that is green before any work proves nothing.
6. Recovery path (60 seconds). Read S3's recovery line. List the four levers: review on a branch before a pull request, comment `@copilot` on the pull request, push your own commits to the branch, close the pull request and re-slice.

## What Learners Should Observe

- One broad slice fails for three separate reasons, and each reason is a line the tool prints.
- Dependencies produce an order: the human decision and the first agent slice go first, and later slices wait for merged pull requests.
- Each slice has an owner, and the human-only slice has no agent command.
- Every agent slice has a command that is red before the work.

## If Something Fails

- Copilot Chat output is unusable or the service is unavailable: skip step 3 and say that live output varies. Continue with step 4.
- `java` reports a version older than 21: the sources use records and switch expressions. Install the pinned JDK 21.
- The `--repo` path is wrong: the tool reports which file or folder it could not find. Fix the path relative to the primary repository root.

## Takeaway

A broad request becomes agent work only after you give each slice a boundary, an order, a command that proves it and a way back.
