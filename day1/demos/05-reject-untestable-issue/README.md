# Demo 5.2: An Issue Rejected for Untestable Criteria, and the Fix

Session 5: Designing Work and Issues for Agents

## Goal

Run the same check on a vague issue and on its rewrite, read the exact reasons for the rejection, and see that the accepted issue's commands run and start red.

## What You Need

- JDK 21 or newer (`java -version`). The Java file runs with the single-file launcher (`java CheckIssue.java`), so there is no package and no build step.
- Maven, for the `--expect-red` step, which runs the issue's commands.
- A terminal at the root of the `build-ai-agents-companion` repository. All paths below are relative to that root.
- No Copilot call is needed.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This walkthrough |
| `CheckIssue.java` | Static checks plus `--run` and `--expect-red` modes |
| `issue-rejected.md` | A vague issue: a folder as the allowed files, no commands, vague words |
| `issue-fixed.md` | The same intent rewritten with named files, three criteria and a command each |

All files are in `day1/demos/05-reject-untestable-issue/`. The check runs against the sample project in `day1/lab5_1_issue-refactoring-clinic/start`, passed with `--repo`.

## Setup

1. Check the Java version. Any JDK from 21 upward works:

   ```bash
   java -version
   ```

2. Run the sample project's tests once in `day1/lab5_1_issue-refactoring-clinic/start`. Maven downloads dependencies on the first run, so doing it now keeps step 4 fast.

   ```bash
   mvn -q test
   ```

3. In VS Code, open `issue-rejected.md` and `issue-fixed.md` side by side.

## Steps

1. Read the rejected issue.

   Do: read `issue-rejected.md` without running anything. Pick one acceptance criterion that you could not turn into a command.

   Expect: all three criteria ("handled properly", "clear and user friendly", "clean and performs well") are opinions. Nobody can run "handled properly".

2. Run the check on the rejected issue.

   Do: run

   ```bash
   java day1/demos/05-reject-untestable-issue/CheckIssue.java day1/demos/05-reject-untestable-issue/issue-rejected.md --repo day1/lab5_1_issue-refactoring-clinic/start
   ```

   Expect: `RESULT: FAIL (3 of 11 checks failed)`. The failures are:

   - `allowed-files`: the entry is a folder, not a file.
   - `criteria-commands`: no command on criteria 1, 2 and 3.
   - `criteria-wording`: vague words (properly, user friendly, clean).

   Match each failure to the line of the issue it points at, and say what a reviewer could not do with it.

3. Compare with the fix.

   Do: read `issue-fixed.md` next to the rejected issue. Each rewrite replaces something vague:

   - "invalid expenses" becomes amounts of zero or less.
   - "handled properly" becomes an `IllegalArgumentException` whose message contains `amount`.
   - "clean and performs well" becomes the whole suite passing with no edits to existing tests.
   - The folder becomes two named files.

   Expect: three criteria, each with a `Command:` line, and a non-goals section that names what stays out.

4. Run the check on the fixed issue, with execution.

   Do: run

   ```bash
   java day1/demos/05-reject-untestable-issue/CheckIssue.java day1/demos/05-reject-untestable-issue/issue-fixed.md --repo day1/lab5_1_issue-refactoring-clinic/start --expect-red
   ```

   Expect: `RESULT: PASS (15 checks)`. Two commands report `currently red because no matching tests exist yet` and one (the whole suite) is `currently green`. Red is right here: the work has not been done, and a command that is already green cannot tell you the agent finished.

5. Try hidden guidance.

   Do: add `<!-- keep it small -->` anywhere in `issue-fixed.md` and rerun the command from step 4. Then undo the edit.

   Expect: the `no-html-comments` check fails, giving `RESULT: FAIL (1 of 15 checks failed)`. HTML comments in an issue are not passed to the agent, so the text would never reach it, even though you can read it fine.

## What You Should Have Observed

- Each rejection has a named reason, and each reason maps to a line of the issue.
- The fixed issue names the exact exception, the exact files and a command per criterion.
- Red before the work is a feature of a good criterion command.
- Text hidden in an HTML comment is rejected even though a human reads it fine.

## Troubleshooting

- The `--repo` path is wrong: `allowed-files` fails with a file that does not exist. Run the command from the root of the `build-ai-agents-companion` repository.
- Maven is slow on first run: the dependencies download once. Run `mvn -q test` in `day1/lab5_1_issue-refactoring-clinic/start` first, as in Setup.
- This demo does not implement the fixed issue, so it does not prove the issue can be satisfied. Lab 5.1 (`day1/lab5_1_issue-refactoring-clinic/`) shows the same idea with a reference implementation in `solution/`.

## Notes

- `CheckIssue.java` is a course-authored check, not a GitHub feature. It is the same file that Lab 5.1 uses, copied here so the demo runs on its own.
- The five section names, the three-criteria rule and the non-goals section are course conventions.
- Two GitHub-sourced facts sit behind the check: the agent receives only the issue text it is given at assignment, and HTML comments are not passed to it.

## Takeaway

An acceptance criterion is testable when a command can fail it. Write the command first and the wording follows.
