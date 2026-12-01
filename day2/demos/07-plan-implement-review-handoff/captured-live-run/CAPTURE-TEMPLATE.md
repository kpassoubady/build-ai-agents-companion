# Captured Live Run: Template for the Instructor

STATUS: NOT CAPTURED. Nothing in this file is real agent output. Do not present it as one until you have run the steps below and filled in every field. Delete this status line only when the capture is real.

Purpose: a recording of a real planner, implementer and reviewer handing work through `docs/plans/month-total-plan.md`, committed with the demo so a later class can see what agents produced and that the same gates pass on it. The offline replay in `README.md` uses supplied files. This capture is the evidence that the handoff happened.

## Capture Record (fill in)

| Field | Value |
| :--- | :--- |
| Date captured | |
| Captured by | |
| VS Code version | |
| Copilot harness and permission level (as shown in the picker) | |
| Model for each session (planner, implementer, reviewer) | |
| Whether `planner` and `reviewer` showed in the picker from `.github/agents` | |
| Whether the planner wrote the file without help from you | |
| Edits you made to any agent output (list them, or write none) | |

## Steps

Run from the companion repository root.

```bash
DEMO=day2/demos/07-plan-implement-review-handoff
WORK=$(mktemp -d)
cp -R $DEMO/project $WORK/baseline
cp -R $DEMO/project $WORK/project
echo $WORK
```

1. Open `$WORK/project` in VS Code. Run README steps A1, B1 and C2 in three separate sessions with the prompts given there. Do not paste output from one session into the next.
2. Save the agents' files unedited:

   ```bash
   CAP=$DEMO/captured-live-run
   cp $WORK/project/docs/plans/month-total-plan.md $CAP/plan.md
   cp $WORK/project/docs/plans/month-total-review.md $CAP/review.md
   (cd $WORK && diff -ruN -x target -x approvals.md baseline project > "$OLDPWD/$CAP/implementation.diff")
   ```

   The plan and review you saved are the agent outputs. If you had to fall back to the prepared files in any step, that step is not live. Record which one in the table above.
3. Run the gates on the capture and paste the output below:

   ```bash
   java $DEMO/HandoffGate.java check-plan $CAP/plan.md --project $WORK/baseline
   cp -R $WORK/baseline $WORK/replay && patch -s -d $WORK/replay -p1 < $CAP/implementation.diff
   (cd $WORK/replay && mvn -q test; echo "mvn exit code: $?")
   java $DEMO/HandoffGate.java check-scope $CAP/plan.md --baseline $WORK/baseline --project $WORK/replay
   java $DEMO/HandoffGate.java check-review $CAP/review.md --plan $CAP/plan.md
   ```

## Gate Results (fill in)

| Check | Expected if the capture is usable | Observed |
| :--- | :--- | :--- |
| `check-plan` | `PASS` | |
| `mvn -q test` on the replayed diff | exit code 0 | |
| `check-scope` | `PASS` | |
| `check-review` | `PASS` | |

A real agent run may fail a gate. If it does, keep the capture and record the finding. A failed gate on real output is a better teaching example than a clean supplied one. Do not edit the agents' files to make a gate pass.

## Files to commit with this capture

- `plan.md`, `implementation.diff`, `review.md`: the unedited agent outputs.
- This file with the capture record and gate results filled in.
- Remove the STATUS line at the top only after all of the above are true.
