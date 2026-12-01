#!/usr/bin/env bash
# Demo 10 - Governed Cross-Tool Workflow: offline dry run of the two decision points.
# Day 2 - Session 10
#
# Goal: show with real Maven runs that (1) a weak test suite lets a boundary mutation survive and a second
# tool's finding fixes it, and (2) an out-of-scope edit is reverted by hand with one Git command.
#
# This script replays the saved agent run (patches), so it needs no Copilot and no network once Maven
# dependencies are cached. It does not replace the live VS Code steps in the runbook.
#
# Requires: JDK 21, Maven, Git, perl.
# Run: bash day2/demos/10-verify-demo.sh   (from the companion repository root)

set -eu

HERE="$(cd "$(dirname "$0")" && pwd)"
FIXTURE="$HERE/10-governed-workflow-fixture"
PATCHES="$HERE/10-governed-workflow-patches"
WORK="$(mktemp -d)/demo10"
FAILS=0

say() { printf '\n--- %s ---\n' "$1"; }
tests_line() { mvn -B test 2>&1 | grep -E '^\[(INFO|ERROR)\] Tests run:.*Skipped: [0-9]+$' | tail -1 | sed -E 's/^\[[A-Z]+\] //'; }
expect() { # expect "label" "ok|bad"
  if [ "$2" = "ok" ]; then echo "PASS  $1"; else echo "FAIL  $1"; FAILS=$((FAILS + 1)); fi
}
green() { mvn -q test > /dev/null 2>&1 && echo ok || echo bad; }

mkdir -p "$WORK" && cp -R "$FIXTURE/." "$WORK/" && cd "$WORK"
git init -q && git add -A && git -c user.name=demo -c user.email=demo@example.invalid commit -q -m baseline

say "Baseline"
echo "$(tests_line)"
expect "baseline suite is green" "$(green)"

say "Step 3: apply the saved agent run (plan approved, one bounded change)"
git apply "$PATCHES/agent-run.patch"
echo "$(tests_line)"
expect "suite is green after the agent run" "$(green)"

say "Decision point 1: a second tool improves the result"
echo "Mutation: change 'over the threshold' (> 0) to 'at least' (>= 0)."
bash "$PATCHES/mutate-boundary.sh" on
if [ "$(green)" = "ok" ]; then
  expect "weak tests: the mutation SURVIVES (suite stays green), so the boundary is unguarded" "ok"
else
  expect "weak tests: the mutation SURVIVES" "bad"
fi
bash "$PATCHES/mutate-boundary.sh" off
echo "Read-only reviewer finding: no test sits exactly on the threshold. Apply the added test."
git apply "$PATCHES/review-fix.patch"
bash "$PATCHES/mutate-boundary.sh" on
if [ "$(green)" = "bad" ]; then
  expect "after the fix: the same mutation is KILLED (a test fails)" "ok"
else
  expect "after the fix: the same mutation is KILLED" "bad"
fi
bash "$PATCHES/mutate-boundary.sh" off
expect "suite is green again with the boundary test and the original code" "$(green)"

say "Decision point 2: manual is faster and safer"
git status --short
echo "ExpenseServiceTest.java is not in the issue's allowed list, so it is reverted by hand."
git checkout -- src/test/java/com/example/expensetracker/ExpenseServiceTest.java
git status --short
echo "$(tests_line)"
expect "suite is green after the manual revert" "$(green)"
CHANGED="$(git status --short | sed -E 's/^.. //' | sort | tr '\n' ' ')"
echo "Changed files: $CHANGED"
expect "only the two allowed files remain changed" "$([ "$CHANGED" = "src/main/java/com/example/expensetracker/ExpenseService.java src/test/java/com/example/expensetracker/LargeExpensesTest.java " ] && echo ok || echo bad)"

say "Step 6: the CI step, locally"
VERIFY="$(mvn --batch-mode verify 2>&1 | grep -E 'BUILD (SUCCESS|FAILURE)' | tail -1)"
echo "$VERIFY"
expect "mvn --batch-mode verify (what ci.yml runs) succeeds" "$(echo "$VERIFY" | grep -q SUCCESS && echo ok || echo bad)"

say "Fixture guards"
expect "ci.yml has no paths filter" "$(grep -q 'paths:' .github/workflows/ci.yml && echo bad || echo ok)"
expect "test-reviewer agent lists only read and search tools" "$(grep -q "^tools: \['read', 'search'\]" .github/agents/test-reviewer.agent.md && echo ok || echo bad)"
expect "test-reviewer agent has no handoffs field" "$(grep -q 'handoffs' .github/agents/test-reviewer.agent.md && echo bad || echo ok)"

echo
if [ "$FAILS" -eq 0 ]; then
  echo "RESULT: PASS (dry run in $WORK)"
  echo "Takeaway: the second tool found what the first run missed, you proved it with a mutation, and one Git command removed the out-of-scope edit."
else
  echo "RESULT: FAIL ($FAILS checks failed; dry run in $WORK)"
  exit 1
fi
