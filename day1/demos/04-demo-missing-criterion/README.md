# Demo 4.2: A Missing Criterion and the Plan That Skips It

Session 4: Prompting Patterns as Task Specifications

Goal: get a plan from a specification that omits the year criterion, score it per numbered criterion, and compare it with the plan from the complete specification. This takes about 20 minutes.

## What You Need

- JDK 21 or newer and Maven (`java -version` and `mvn -version` must both report 21 or newer).
- VS Code with GitHub Copilot Chat.
- A clone of the companion repository (`build-ai-agents-companion`). Paths below that start with `day1/` or `sample-repo` are relative to its root.
- You do not need to have done Demo 4.1. The setup below is self-contained.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This walkthrough |
| `spec-complete.md` | Four criteria including the year criterion |
| `spec-missing-criterion.md` | The same specification with criterion 4 (the year) removed |
| `plan-fallback.md` | Illustrative plan. Use it only if Copilot is unavailable, or to compare against after you have scored your own plan |
| `MissingCriterionCheck.java` | Runs the checks of both specifications against two implementations |

## Setup

1. From the companion repository root, copy the sample repository to a scratch folder. If you still have `/tmp/expense-demo` from Demo 4.1, you can reuse it and skip this command.

   ```bash
   cp -R sample-repo /tmp/expense-demo
   ```

2. Copy both specification files into `docs/specs/` of the scratch copy, still from the companion repository root:

   ```bash
   mkdir -p /tmp/expense-demo/docs/specs
   cp day1/demos/04-demo-missing-criterion/spec-complete.md day1/demos/04-demo-missing-criterion/spec-missing-criterion.md /tmp/expense-demo/docs/specs/
   ```

3. Open `/tmp/expense-demo` in VS Code. In the integrated terminal, run `mvn -q test` and confirm it passes with no failures.
4. Open Copilot Chat in agent mode. Start a new chat for each plan so earlier answers do not leak into the next one.
5. Keep one idea in mind: a plan can be scored only against what was written.

You will not apply any plan in this demo. Do not let Copilot edit files.

## Steps

### 1. Plan from the incomplete specification (about 3 minutes)

Do: in a new chat in agent mode, send:

```text
Read docs/specs/spec-missing-criterion.md, ExpenseService.java, and ExpenseServiceTest.java.
Produce an implementation plan only and do not edit any file. For each numbered acceptance
criterion, name the plan step that implements it and the test that checks it.
```

Expect: a plan with a step and a test for each of criteria 1, 2, and 3.

### 2. Score the plan (about 3 minutes)

Do: mark criteria 1, 2, and 3 as covered, partly, or missing. Then answer one question: what key type does the plan use for a month, and where in the specification does it say whether the year matters?

Expect: all three criteria covered, and no sentence in the specification that settles the year question.

### 3. Decide which result you got

Copilot output varies between runs, so there are two branches.

- The plan keys by month name only, or says nothing about the year: the gap is visible. Criteria 1 to 3 would all score full marks while the feature merges March 2025 with March 2026.
- The plan keys by year and month on its own: the plan covered an unwritten behavior, but you cannot score it, because no criterion asks for it, and a second run may not do the same. Open `plan-fallback.md` as an example of the other outcome. It is illustrative, not a recorded Copilot output.

### 4. Plan from the complete specification (about 3 minutes)

Do: start a new chat in agent mode and send the same prompt with `spec-complete.md`:

```text
Read docs/specs/spec-complete.md, ExpenseService.java, and ExpenseServiceTest.java.
Produce an implementation plan only and do not edit any file. For each numbered acceptance
criterion, name the plan step that implements it and the test that checks it.
```

Expect: the plan now has a step and a test that address criterion 4, the year. Compare it with the plan from step 1.

### 5. Run the evidence (about 2 minutes)

Do: from the companion repository root, run:

```bash
java day1/demos/04-demo-missing-criterion/MissingCriterionCheck.java
```

Expect: two blocks of output. Read the two summary lines for Implementation A (month name only): the incomplete specification's checks are GREEN while the complete specification's checks are RED, because criterion 4 fails. Implementation B (year and month) is GREEN on both.

What it means: a green run of checks derived from the incomplete specification does not catch the missing behavior.

## What You Should Have Seen

- A plan is scored against the numbered criteria that exist, and the score is full even when the unwritten behavior is wrong.
- The same task with criterion 4 restored gets a plan step and a test for the year.
- A green run of checks derived from the incomplete specification does not catch the missing behavior.
- Live output can differ from the prediction, and scoring is how you tell luck from coverage.

## Takeaway

Write down the behavior you care about. A plan, a patch, or a green test run can only be judged against what is on the page.

## Troubleshooting

- Copilot output is unusable or the session is unavailable: read `plan-fallback.md` (labelled illustrative) and continue with step 5.
- `mvn -q test` is only the baseline check in setup. Do not apply the plan.

## Notes

- The claim "a missing acceptance criterion produces a plan that skips it" is a demonstration outcome in this course, not a published finding.
- Copilot output varies between runs, which is why step 3 has a branch for each result.
- `MissingCriterionCheck.java` is an illustration written by the course authors, not Copilot output. It runs real code. It has no package declaration, so it runs with the single-file launcher (`java File.java`) on JDK 21 or newer.
