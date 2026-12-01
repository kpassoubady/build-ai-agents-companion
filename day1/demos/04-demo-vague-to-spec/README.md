# Demo 1: Vague Request to Task Specification

Day 1, Session 4 (Prompting Patterns as Task Specifications). Instructor-led, about 6 minutes inside the 30 minute Concept and Demo block. Slide: "Demo: Vague Request to Task Specification".

Goal: rewrite one vague feature request into a task specification live, in VS Code with Copilot agent mode, and show that a numbered criterion can become a runnable check.

## Adaptation Note

The course demo standards are written for Python and for demo scripts that print results. This demo is a live VS Code and Copilot session on the Java sample repository, plus one single-file Java program that runs the criteria as checks. The Java file has no package declaration so it runs with the single-file launcher (`java File.java`) on JDK 21 or newer. The demo folder lives in the primary repository under `day1/demos/` as the course request specified.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This runbook |
| `spec-target.md` | Instructor reference for the specification you build live |
| `CriteriaAsChecks.java` | Instructor reference: runs the six criteria of `spec-target.md` as executable checks. It does not read the specification written live |

## Before Class

1. Copy the sample repository to a scratch folder so the companion repository stays clean: `cp -R <companion>/sample-repo /tmp/expense-demo` and open `/tmp/expense-demo` in VS Code.
2. Run `mvn -q test` in the integrated terminal. It must exit quietly with no failures.
3. Open Copilot Chat, switch to agent mode, and confirm the session is a Copilot harness session (the default for new sessions). Prompt files are not used in this demo.
4. Create an empty file `docs/specs/monthly-totals-spec.md` and keep `spec-target.md` closed on a second screen.
5. From the primary repository root, run `java day1/demos/04-demo-vague-to-spec/CriteriaAsChecks.java` once to confirm six PASS lines, and decide which one you will point at.

## Run of Show

1. Show the request (30 seconds). Type into the chat input, without sending: `Add a way to see spending by month.` Ask the room privately for one minute: what would an agent have to guess? Collect three answers on the board.
2. Ask Copilot for the open decisions (90 seconds). Send:

   ```text
   Do not plan and do not edit files. Read ExpenseService.java and ExpenseServiceTest.java.
   List the decisions the request "Add a way to see spending by month" leaves open, as questions.
   ```

   Compare the room's list with Copilot's. Expected: both raise the year, empty months, and the return type. Copilot's list will vary between runs.
3. Write the specification live (3 minutes) in `docs/specs/monthly-totals-spec.md`. Use the template sections in this order: Goal, Constraints, Acceptance criteria, Verification, Stop conditions. Turn each agreed answer into one numbered criterion. Use `spec-target.md` only as a checklist.
4. Run the verification command (30 seconds): `mvn -q test` in the terminal. Say what it proves (the project builds and today's tests pass) and what it cannot prove yet (the new feature, which has no tests).
5. Show one criterion as a check (30 seconds): run `java day1/demos/04-demo-vague-to-spec/CriteriaAsChecks.java` and point at the PASS line for one criterion the room wrote. Say that this file is the instructor's reference for `spec-target.md` (six checks), not a test of the room's specification, and that each criterion in the room's file could be turned into a check the same way. Do not claim the counts match.

## What Learners Should Observe

- The vague sentence hides at least four decisions, and the room found most of them.
- Each decision became one numbered, testable sentence.
- The verification command was run before it was trusted.
- One criterion from the room's list, written as a check, is something a program can pass or fail. The Java output is a reference for `spec-target.md`, so the room's criteria may be more or fewer than its six checks.

## If Something Fails

- Copilot is slow or unavailable: use the room's list and `spec-target.md`, and say so.
- Copilot's list differs from the room's: that is fine, merge the two and note which items only one side found.
- `java` reports a version error: use JDK 21 or newer, or open the file in VS Code and use the Run action.

## Takeaway

A specification turns each guess into a numbered statement that one test can check. Carry the finished file forward: Demo 2 uses a version of it.
