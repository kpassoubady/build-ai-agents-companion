# Verification Notes for the Solution

These notes record how the corrected `AGENTS.md` was verified and what a learner should expect to see.

## What Changed From the Broken File

| Defect in start | Fix in solution |
| :--- | :--- |
| Current task section naming issue 42, a Friday demo, and a TODO | Section deleted entirely. Task text belongs in an issue. |
| Dependencies line permitting AssertJ and Mockito | Line deleted, not reworded. The instructions file already forbids new dependencies without approval, so the rule keeps one home. |
| No build or test command | Commands section added near the top with `mvn -q test` and a single-class variant. |
| Verification said "the tests pass" with no command | Verification now names `mvn -q test`. |

The corrected file has 18 lines and 93 words, well inside the 60 line and 400 word limits.

## Mechanical Evidence

From the lab folder:

```bash
bash check.sh start --maven      # expected: FAIL on three checks, baseline mvn passes
bash check.sh solution --maven   # expected: all checks passed
```

The start snapshot fails the transient task, build command, and contradiction checks. The solution passes every check, and `mvn -q test` passes in both snapshots because the Java sources and tests are identical.

## Manual Evidence in VS Code

Open `solution/` as the workspace.

1. Chat: Open Customizations lists `AGENTS.md` under Instructions. This confirms discovery, not compliance.
2. A response in agent mode lists `AGENTS.md` in its References section, where that section is available. This confirms inclusion, not compliance.
3. Asking for a plan for the request in `SUPPLIED-TASK.md` should produce a plan that verifies with `mvn -q test` and adds no dependency. This is a behavioral check. Model output varies, so a plan that omits the command is a finding to discuss, not proof that the file failed to load.

Asking Copilot to describe its own workflow is not a documented way to confirm that a file loaded and is not used here.

## Design Notes

Instructions are model-driven guidance, not enforcement. Rules that must hold, such as passing tests, belong in the Maven build, CI, and code review as well as in this file.
