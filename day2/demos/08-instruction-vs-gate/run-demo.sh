#!/usr/bin/env bash
# Demo - An instruction asks for tests, a gate fails the change
# Day 2 - Session 8
#
# Goal: See that an instruction file cannot stop a broken change, and that the command a GitHub
# Actions job runs (mvn -B test) exits non-zero on that same change, which is what turns the
# required check red.
#
# Verified by this script: the exit code of the same command the job runs, and the workflow YAML checks.
# Not run by this script: GitHub Actions itself (see the optional live run in README.md).
#
# Works on a temporary copy of fixture/. Nothing in the fixture folder changes.
# No API key needed. Needs JDK 21, Maven, Git and python3 with PyYAML. Maven needs network or a warm ~/.m2.
#
# Run: bash day2/demos/08-instruction-vs-gate/run-demo.sh

set -uo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
rsync -a --exclude target "$HERE/fixture/" "$WORK/"
cd "$WORK"

step() { printf '\n=== %s ===\n' "$1"; }

step "1. The instruction asks for tests"
cat .github/copilot-instructions.md

step "2. The change is committed anyway"
git init -q
git config user.email demo@example.com
git config user.name "Demo"
git add -A
git commit -q -m "Agent change: relax the amount check"
echo "git commit exit code: $?"
echo "Nothing local read the instruction before the commit. It is advice to the model."

step "3. The command the Actions job runs"
echo '$ mvn -B test'
mvn -B test 2>&1 | grep -E 'Tests run:.*Fail|FAIL|BUILD|expected' | head -8
red=${PIPESTATUS[0]}
echo "mvn exit code: $red"
if [ "$red" -ne 0 ]; then
  echo "Verified here: the same command the job runs exits non-zero on this change."
  echo "Inferred, not run here: that exit fails the step, the job test goes red, and a required check on test blocks the merge button."
fi

step "4. The workflow that makes this a gate"
python3 "$HERE/check-workflow.py" "$WORK/.github/workflows/ci.yml"

step "5. Weaken the gate with one added line"
awk '{print} /^    branches: \[main\]/ && !done {print "    paths: [\"src/main/**\"]"; done=1}' "$WORK/.github/workflows/ci.yml" > "$WORK/weak-ci.yml"
diff "$WORK/.github/workflows/ci.yml" "$WORK/weak-ci.yml"
python3 "$HERE/check-workflow.py" "$WORK/weak-ci.yml"
echo "check-workflow exit code: $?  (a FAIL line above is the expected result)"

step "6. Fix the guard and rerun the same command"
sed -i.bak 's/amount.signum() < 0/amount.signum() <= 0/' src/main/java/com/example/expensetracker/Expense.java
rm -f src/main/java/com/example/expensetracker/Expense.java.bak
echo '$ mvn -B test'
mvn -B test 2>&1 | grep -E 'Tests run:.*Fail|BUILD' | tail -3
green=${PIPESTATUS[0]}
echo "mvn exit code: $green"

echo
echo "Takeaway: the instruction asked and the commit went through. The same command the job runs exits 1 on the broken change. A required check that runs it on GitHub is what would refuse the merge (see the optional live run in README.md)."
[ "$red" -ne 0 ] && [ "$green" -eq 0 ]
