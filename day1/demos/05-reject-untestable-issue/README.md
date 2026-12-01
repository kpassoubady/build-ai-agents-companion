# Demo 2: An Issue Rejected for Untestable Criteria, and the Fix

Day 1, Session 5 (Designing Work and Issues for Agents). Instructor-led, about 6 minutes. Slide: "Demo: Reject the Untestable Issue".

Goal: run the same check on a vague issue and on its rewrite, read the exact reasons for the rejection, and see that the accepted issue's commands run and start red.

## Adaptation Note

The course demo standards are written for Python and for the `demos` Java package run through Maven. This demo uses the Java 21 single-file source launcher (`java File.java`), so it has no package declaration and no build step. The folder lives in the primary repository under `day1/demos/` as the course request specified.

`CheckIssue.java` here is the same file that learners use in Lab 5.1, copied so the demo runs on its own. It is a course-authored check, not a GitHub feature. The five section names, the three-criteria rule and the non-goals section are course conventions. The two GitHub-sourced facts behind it are that the agent receives only the issue text it is given at assignment, and that HTML comments are not passed to it.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This runbook |
| `CheckIssue.java` | Static checks plus `--run` and `--expect-red` modes |
| `issue-rejected.md` | A vague issue: a folder as the allowed files, no commands, vague words |
| `issue-fixed.md` | The same intent rewritten with named files, three criteria and a command each |

## Before Class

1. Complete the pre-class dry run in the Demo 1 runbook. Item 1 matters most here: if you show the issue in the GitHub UI, confirm the Assignees flow first.
2. Terminal at the root of the `build-ai-agents` repository, companion repository as its sibling directory. In VS Code, open `issue-rejected.md` and `issue-fixed.md` side by side.
3. The slide "Testable or Not" is behind you.

## Run of Show

1. Read the rejected issue (60 seconds). Ask the room to point at one criterion they could not turn into a command. Do not run anything yet.
2. Run the check on the rejected issue (90 seconds):

   ```bash
   java day1/demos/05-reject-untestable-issue/CheckIssue.java day1/demos/05-reject-untestable-issue/issue-rejected.md --repo ../build-ai-agents-companion/day1/lab5_1_issue-refactoring-clinic/start
   ```

   Expected: `RESULT: FAIL (3 of 11 checks failed)`. The failures are `allowed-files` (a folder, not a file), `criteria-commands` (no command on criteria 1, 2 and 3) and `criteria-wording` (properly, user friendly, clean). Say what a reviewer could not do with each criterion: nobody can run "handled properly".
3. Fix it live (2 minutes). Say what each rewrite replaces: "invalid expenses" becomes amounts of zero or less, "handled properly" becomes an `IllegalArgumentException` whose message contains `amount`, "clean and performs well" becomes the whole suite passing with no edits to existing tests, and the folder becomes two named files. Then open `issue-fixed.md` rather than typing it all.
4. Run the check on the fixed issue with execution (90 seconds):

   ```bash
   java day1/demos/05-reject-untestable-issue/CheckIssue.java day1/demos/05-reject-untestable-issue/issue-fixed.md --repo ../build-ai-agents-companion/day1/lab5_1_issue-refactoring-clinic/start --expect-red
   ```

   Expected: `RESULT: PASS (15 checks)`. Two commands report `currently red because no matching tests exist yet` and one is green. Say why red is right: the work has not been done, and a command that is already green cannot tell you the agent finished.
5. Hidden guidance (30 seconds). Add `<!-- keep it small -->` anywhere in the fixed issue and rerun the command from step 4. The `no-html-comments` check fails. Say that HTML comments in an issue are not passed to the agent, so the text would never reach it. Undo the edit.

## What Learners Should Observe

- Each rejection has a named reason, and each reason maps to a line of the issue.
- The fixed issue names the exact exception, the exact files and a command per criterion.
- Red before the work is a feature of a good criterion command.
- Text hidden in an HTML comment is rejected even though a human reads it fine.

## If Something Fails

- The `--repo` path is wrong: `allowed-files` fails with a file that does not exist. Fix the path relative to the repository root.
- Maven is slow on first run: the dependencies download once. Run `mvn -q test` in the lab `start/` folder the day before.
- If you want evidence that the fixed issue can be satisfied, say plainly that this demo does not implement it. Lab 5.1 shows the same idea with a reference implementation in `solution/`.

## Takeaway

An acceptance criterion is testable when a command can fail it. Write the command first and the wording follows.
