# Demo 2: A Missing Criterion and the Plan That Skips It

Day 1, Session 4 (Prompting Patterns as Task Specifications). Instructor-led, about 6 minutes after the prediction check slide. Slide: "Demo: A Missing Criterion and the Plan That Skips It".

Goal: show a plan produced from a specification that omits the year criterion, score it per numbered criterion, and compare it with the plan from the complete specification.

## Adaptation Note

The causal claim "a missing acceptance criterion produces a plan that skips it" is a demonstration outcome in this course, not a published finding. Copilot output varies between runs, so the runbook has a branch for each result. `MissingCriterionCheck.java` is an illustration written by the course authors, not Copilot output. It runs real code, and it uses the single-file launcher, so it has no package declaration. The demo folder lives in the primary repository under `day1/demos/` as the course request specified.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This runbook |
| `spec-complete.md` | Four criteria including the year criterion |
| `spec-missing-criterion.md` | The same specification with criterion 4 (the year) removed |
| `plan-fallback.md` | Illustrative plan, use only if Copilot is unavailable |
| `MissingCriterionCheck.java` | Runs the checks of both specifications against two implementations |

## Before Class

1. Use the scratch copy of the sample repository from Demo 1, or create it with `cp -R <companion>/sample-repo /tmp/expense-demo`. Run `mvn -q test` and confirm it passes.
2. Copy both specification files into `docs/specs/` of the scratch copy.
3. Open Copilot Chat in agent mode. Start a new chat for each plan so earlier answers do not leak into the next one.
4. Keep the chat check slide answer in mind: a plan can be scored only against what was written.

## Run of Show

1. Plan from the incomplete specification (90 seconds). New chat, agent mode. Send:

   ```text
   Read docs/specs/spec-missing-criterion.md, ExpenseService.java, and ExpenseServiceTest.java.
   Produce an implementation plan only and do not edit any file. For each numbered acceptance
   criterion, name the plan step that implements it and the test that checks it.
   ```

2. Score it on screen (90 seconds). Mark criteria 1, 2, and 3 as covered, partly, or missing. Then ask the room one question: what key type does the plan use for a month, and where in the specification does it say whether the year matters?
3. Branch on the result.
   - The plan keys by month name only, or says nothing about the year: the gap is visible. Say that criteria 1 to 3 would all score full marks while the feature merges March 2025 with March 2026.
   - The plan keys by year and month on its own: say so plainly. The plan covered an unwritten behavior, but you cannot score it, and a second run may not do the same. Offer `plan-fallback.md` as an example of the other outcome, labelled illustrative.
4. Plan from the complete specification (90 seconds). New chat, same prompt with `spec-complete.md`. Point at the step and the test that now address criterion 4.
5. Run the evidence (60 seconds): `java day1/demos/04-demo-missing-criterion/MissingCriterionCheck.java` from the primary repository root. Read the two summary lines for implementation A: the incomplete specification's checks are GREEN while the complete specification's checks are RED. Implementation B is GREEN on both.

## What Learners Should Observe

- A plan is scored against the numbered criteria that exist, and the score is full when the unwritten behavior is wrong.
- The same task with criterion 4 restored gets a plan step and a test for the year.
- A green run of checks derived from the incomplete specification does not catch the missing behavior.
- Live output can differ from the prediction, and scoring is how you tell luck from coverage.

## If Something Fails

- Copilot output is unusable or the session is unavailable: show `plan-fallback.md`, labelled illustrative, and continue with step 5.
- `mvn -q test` is not needed in this demo beyond the baseline check; do not apply the plan.

## Takeaway

Write down the behavior you care about. A plan, a patch, or a green test run can only be judged against what is on the page.
