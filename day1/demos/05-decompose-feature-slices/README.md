# Demo 5.1: Decompose a Broad Feature into Agent-Sized Slices

Session 5: Designing Work and Issues for Agents

## Goal

Take one broad request, see why it fails as a single agent task, then slice it so that each slice has bounded scope, explicit dependencies, a testable outcome and a recovery path. For each slice you also decide whether it is agent-only, human-only or collaborative.

The broad request you work with is: "Add spending limits per category, with overspend alerts, a report and saving between runs."

## What You Need

- JDK 21 or newer (`java -version`). The Java files run with the single-file launcher (`java File.java`), so there is no package and no build step.
- Maven, for the optional `--run` step.
- VS Code with GitHub Copilot Chat, for step 3 only. Steps 1, 2, 4, 5 and 6 need no Copilot call.
- A terminal at the root of the `build-ai-agents-companion` repository. All paths below are relative to that root.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This walkthrough |
| `SlicePlan.java` | Parses a plan, validates every slice, orders slices into assignment waves, optionally runs each outcome command |
| `slices-too-broad.txt` | The whole feature pasted as one agent slice. The tool rejects it |
| `slices-spending-limits.txt` | Four slices with owners, dependencies, commands and recovery paths. The tool accepts it |

All files are in `day1/demos/05-decompose-feature-slices/`.

## Setup

1. Check the Java version. Any JDK from 21 upward works:

   ```bash
   java -version
   ```

2. Optional: confirm the sample project builds. Run this in `day1/lab5_1_issue-refactoring-clinic/start` and expect it to pass with 6 tests. The first run downloads dependencies, so doing it now keeps step 5 fast.

   ```bash
   mvn -q test
   ```

3. For step 3, open the `day1/lab5_1_issue-refactoring-clinic/start` folder as the workspace in VS Code, with Copilot Chat in plan or agent mode.

## Steps

1. Read the broad request.

   Do: read the request above, then open `slices-too-broad.txt`. It packs the whole feature into one agent slice.

   Expect: one slice that names nine files, an outcome of "Alerts work well and are easy to understand", and an empty recovery line.

2. Reject the single slice.

   Do: run

   ```bash
   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-too-broad.txt
   ```

   Expect: `Verdict: REJECTED, 3 finding(s) to fix`. The three findings are separate problems: nine files in one task, an outcome that is not a command, and no recovery path. Decide which of the three would hurt a reviewer most.

3. Slice it with Copilot.

   Do: in Copilot Chat, send

   ```text
   Read src/main/java/com/example/expensetracker/ExpenseService.java. Do not edit any file. Break this request into
   slices that each fit one pull request: "Add spending limits per category, with overspend alerts, a report and
   saving between runs". For each slice give an owner (agent-only, human-only or collaborative), the slices it depends
   on, the files it changes, one command that proves it, and what to do if the pull request goes wrong.
   ```

   Expect: a list of slices. The output varies between runs. Compare it with `slices-spending-limits.txt`. Check what the answer got right, and look for any slice that has no command or no recovery path. Do not accept it unread.

4. Run the prepared plan.

   Do: run

   ```bash
   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-spending-limits.txt
   ```

   Expect: `Verdict: ACCEPTED, ready to turn into issues`, with Wave 1 holding S1 and S2, Wave 2 holding S3 and Wave 3 holding S4. The waves come from the `depends` lines. Read the owners:

   - S1 is agent-only because a record with validation is small and checkable.
   - S2 is human-only because a product owner decides the threshold.
   - S4 is collaborative because the agent drafts wording and a person edits it and pushes the commit.

5. Show that the outcomes are testable.

   Do: run

   ```bash
   java day1/demos/05-decompose-feature-slices/SlicePlan.java day1/demos/05-decompose-feature-slices/slices-spending-limits.txt --repo day1/lab5_1_issue-refactoring-clinic/start --run
   ```

   Expect: three outcome commands (S1, S3 and S4) report `red before the work, as expected (the test does not exist yet)`. The test classes do not exist yet, so each command fails for the right reason. A command that is green before any work proves nothing. S2 is human-only and has no command.

6. Read a recovery path.

   Do: open `slices-spending-limits.txt` and read S3's `recovery` line.

   Expect: review the branch before opening a pull request, and if the status rules differ from the policy file, close the pull request and put the policy numbers into the issue text. In general you have four levers: review on a branch before opening a pull request, comment `@copilot` on the pull request, push your own commits to the branch, or close the pull request and re-slice.

## What You Should Have Observed

- One broad slice fails for three separate reasons, and each reason is a line the tool prints.
- Dependencies produce an order: the human decision and the first agent slice go first, and later slices wait for merged pull requests.
- Each slice has an owner, and the human-only slice has no agent command.
- Every agent slice has a command that is red before the work.

## Troubleshooting

- Copilot Chat output is unusable or the service is unavailable: skip step 3 and continue with step 4. Live output varies anyway.
- `java` reports a version older than 21: the sources use records and switch expressions. Install JDK 21.
- The `--repo` path is wrong: the tool reports which file or folder it could not find. Run the command from the root of the `build-ai-agents-companion` repository.

## Notes

- `SlicePlan.java` is a check written by the course authors. It is not Copilot output and not a GitHub feature.
- The limit of 4 files per agent slice is a course heuristic. No GitHub source in the course research gives a recommended issue size or file count.
- The rule that a dependent slice waits until the earlier pull request is merged is a course inference, not a GitHub rule. The reason is that the agent reads the issue at assignment and does not see later issue comments.
- Nothing in this demo depends on the GitHub cloud agent, because every command runs locally. If you later try the cloud agent on an issue that needs `mvn -q test`, two things were unverified when the course was researched: whether Maven Central is on the default firewall allowlist (the documentation says Java registries are covered but names no host), and how to pin Java 21 with `actions/setup-java` in `copilot-setup-steps.yml` (the documentation example uses Node). The issue-assignment documentation page was also still labelled public preview, so the click path in the GitHub UI may differ from what you see.

## Takeaway

A broad request becomes agent work only after you give each slice a boundary, an order, a command that proves it and a way back.
