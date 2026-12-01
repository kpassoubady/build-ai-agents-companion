#!/usr/bin/env bash
# Lab 8.1 - acceptance checks
# Day 2 - Session 8
#
# Goal: Verify that a workspace holds a failing-then-passing test for the month boundary bug,
# a working Maven test workflow, a CODEOWNERS rule for the workflow folder, a review rule,
# a verification log, and a governance matrix with a justified merge decision.
#
# Do not edit this script, and do not weaken the checks to get a pass.
# Needs JDK 21 and Maven. No API key. Maven needs network or a warm ~/.m2.
#
# Run: bash check.sh <workspace-dir>
#   e.g. bash check.sh start        (fails on purpose until you finish the lab)
#        bash check.sh solution     (passes)
#        bash check.sh ~/lab-8-1

set -uo pipefail

if [ $# -lt 1 ]; then
  echo "Usage: bash check.sh <workspace-dir>" >&2
  exit 2
fi

HERE="$(cd "$(dirname "$0")" && pwd)"
TARGET="$1"
case "$TARGET" in
  /*|~*) DIR="$TARGET" ;;
  *) if [ -d "$PWD/$TARGET" ]; then DIR="$PWD/$TARGET"; else DIR="$HERE/$TARGET"; fi ;;
esac
[ -d "$DIR" ] || { echo "No such folder: $TARGET" >&2; exit 2; }
DIR="$(cd "$DIR" && pwd)"

WF="$DIR/.github/workflows/ci.yml"
OWNERS="$DIR/.github/CODEOWNERS"
LOG="$DIR/lab/verification-log.md"
PROMPT="$DIR/lab/repair-prompt.md"
RULE="$DIR/lab/review-rule.md"
MATRIX="$DIR/lab/governance-matrix.md"
RECORD="$DIR/lab/reviewer-record.md"
ORIG="$DIR/lab/original/ExpenseService.java.txt"
SVC="src/main/java/com/example/expensetracker/ExpenseService.java"
BASE_TESTS=9
fails=0
warns=0

pass() { echo "  ok    $1"; }
fail() { echo "  FAIL  $1"; fails=$((fails + 1)); }
warn() { echo "  warn  $1"; warns=$((warns + 1)); }
trim() { sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//'; }
lower() { tr '[:upper:]' '[:lower:]'; }
words() { wc -w | tr -d ' '; }
has_todo() { grep -q 'TODO' "$1"; }
# field FILE "Label prefix": value after the first colon of the "- Label...:" line
field() { grep -iE "^- $2[^:]*:" "$1" | head -1 | sed -E 's/^- [^:]+:[[:space:]]*//' | trim; }

echo "Workspace: $DIR"

echo "--- 1. Build and tests ---"
if (cd "$DIR" && mvn -B -q test >/dev/null 2>&1); then pass "mvn -B test passes"; else fail "mvn -B test fails in the workspace"; fi
n_tests="$(grep -rh '@Test' "$DIR/src/test" 2>/dev/null | wc -l | tr -d ' ')"
if [ "$n_tests" -gt "$BASE_TESTS" ]; then pass "$n_tests tests (the supplied suite has $BASE_TESTS)"; else fail "found $n_tests tests, you must add at least one new test beyond the supplied $BASE_TESTS"; fi
for pair in "ExpenseServiceTest:6" "ExpenseTest:3"; do
  name="${pair%%:*}"; want="${pair##*:}"
  got="$(grep -c '@Test' "$DIR/src/test/java/com/example/expensetracker/$name.java" 2>/dev/null || echo 0)"
  if [ "$got" -ge "$want" ]; then pass "$name still has at least $want tests"; else fail "$name has $got tests, expected at least $want; do not delete or skip supplied tests"; fi
done
if grep -rqE '@Disabled|assumeTrue' "$DIR/src/test" 2>/dev/null; then fail "a test is disabled or skipped by assumption"; else pass "no disabled tests"; fi
if grep -qE 'testFailureIgnore|skipTests|maven\.test\.skip' "$DIR/pom.xml"; then fail "pom.xml weakens the build (testFailureIgnore or skip setting)"; else pass "pom.xml does not skip or ignore test failures"; fi

echo "--- 2. Your tests catch the original bug ---"
if [ ! -f "$ORIG" ]; then
  fail "lab/original/ExpenseService.java.txt is missing, so the bug cannot be restored for this check"
else
  chk="$(mktemp -d)"
  mout="$chk.mvn.log"
  if ! cp -R "$DIR/." "$chk/" 2>/dev/null; then
    fail "could not copy the workspace to a temporary folder, so the original bug cannot be restored for this check"
  else
    rm -rf "$chk/target" "$chk/.git"
    if [ ! -f "$chk/pom.xml" ]; then
      fail "the temporary copy has no pom.xml, so the bug-detection run was not performed"
    elif ! cp "$ORIG" "$chk/$SVC"; then
      fail "could not restore the original ExpenseService into the temporary copy, so the bug-detection run was not performed"
    elif (cd "$chk" && mvn -B -q test >"$mout" 2>&1); then
      fail "all tests pass even with the original bug restored; add a test dated on the first or last day of a month"
    elif grep -qE 'Tests run:.*(Failures|Errors): [1-9]' "$mout"; then
      pass "tests fail when the original buggy ExpenseService is restored, so they detect the bug"
    else
      fail "Maven failed on the restored original, but not on a test failure (build or compile problem); the bug-detection run is inconclusive. Last lines: $(tail -n 3 "$mout" | tr '\n' ' ')"
    fi
  fi
  rm -rf "$chk" "$mout"
fi

echo "--- 3. Workflow file ---"
if [ ! -f "$WF" ]; then
  fail ".github/workflows/ci.yml is missing"
else
  if has_todo "$WF"; then fail "ci.yml still contains TODO"; fi
  # Text checks on the workflow with comments removed. No Python or PyYAML needed.
  wf_text="$(sed -E '/^[[:space:]]*#/d; s/[[:space:]]+#.*$//' "$WF")"
  wf_errs=""
  wf_has() { printf '%s\n' "$wf_text" | grep -qE "$1"; }
  wf_has '^[[:space:]]*(on:.*pull_request|pull_request:)' || wf_errs="$wf_errs\n    trigger on: pull_request is missing"
  wf_has '^[[:space:]]*paths(-ignore)?:' && wf_errs="$wf_errs\n    a paths filter leaves a required check Pending"
  wf_has '^  test:[[:space:]]*$' || wf_errs="$wf_errs\n    job id 'test' is missing"
  wf_has 'uses:[[:space:]]*actions/checkout@v7[[:space:]]*$' || wf_errs="$wf_errs\n    actions/checkout@v7 step is missing"
  wf_has 'uses:[[:space:]]*actions/setup-java@v6[[:space:]]*$' || wf_errs="$wf_errs\n    actions/setup-java@v6 step is missing"
  wf_has '^[[:space:]]*distribution:[[:space:]]*.?temurin.?[[:space:]]*$' || wf_errs="$wf_errs\n    setup-java distribution must be temurin"
  wf_has "^[[:space:]]*java-version:[[:space:]]*['\"]?21['\"]?[[:space:]]*\$" || wf_errs="$wf_errs\n    setup-java java-version must be 21"
  wf_has '^[[:space:]]*(-[[:space:]]*)?run:[[:space:]]*mvn -B test[[:space:]]*$' || wf_errs="$wf_errs\n    a step must run: mvn -B test"
  wf_has '^[[:space:]]*(-[[:space:]]*)?if:' && wf_errs="$wf_errs\n    an if: condition can skip the job or step; a skipped required check counts as passing"
  wf_has '^[[:space:]]+contents:[[:space:]]*read[[:space:]]*$' || wf_errs="$wf_errs\n    permissions: contents: read is missing"
  if [ -z "$wf_errs" ]; then
    pass "ci.yml has checkout v7, setup-java v6 Temurin 21, mvn -B test, job 'test', no paths filter, no if:"
  else
    fail "ci.yml does not meet the gate rules:$(printf '%b' "$wf_errs")"
  fi
fi

echo "--- 4. CODEOWNERS ---"
if [ ! -f "$OWNERS" ]; then
  fail ".github/CODEOWNERS is missing"
else
  if has_todo "$OWNERS"; then fail "CODEOWNERS still contains TODO"; fi
  if grep -qE '^/?\.github/workflows/[[:space:]]+@[A-Za-z0-9_./-]+' "$OWNERS"; then pass "CODEOWNERS assigns .github/workflows/ to an owner"; else fail "CODEOWNERS needs a line like: /.github/workflows/ @owner"; fi
  if grep -q 'YOUR-GITHUB-USERNAME' "$OWNERS"; then warn "replace the placeholder owner with a real account before you use this in a repository"; fi
fi

echo "--- 5. Review rule ---"
if [ ! -f "$RULE" ]; then
  fail "lab/review-rule.md is missing"
else
  if has_todo "$RULE"; then fail "review-rule.md still contains TODO"; fi
  chk_name="$(field "$RULE" 'Required status check name')"
  echo "$chk_name" | grep -qiE '(^|[^a-z])test([^a-z]|$)' && pass "required check names the test job" || fail "Required status check name must name the job 'test'"
  appr="$(field "$RULE" 'Required approving reviews' | grep -oE '^[0-9]+' || true)"
  [ -n "$appr" ] && [ "$appr" -ge 1 ] && pass "at least 1 required approving review" || fail "Required approving reviews must be a number of 1 or more"
  for lbl in "Require review from Code Owners" "Require approval of the most recent push"; do
    v="$(field "$RULE" "$lbl" | lower)"
    case "$v" in yes*) pass "$lbl: yes" ;; *) fail "$lbl should be yes" ;; esac
  done
  v="$(field "$RULE" 'Second reviewer role')"
  echo "$v" | grep -qiE 'cannot|can not|not approve|did not' && [ "$(echo "$v" | words)" -ge 10 ] && pass "second reviewer role explains why the requester cannot approve" || fail "Second reviewer role must say who approves and why the requester cannot (10 words or more)"
  v="$(field "$RULE" 'Approve and run workflows')"
  echo "$v" | grep -qi 'approve and run workflows' && echo "$v" | grep -qiE 'read|diff|review' && pass "approve-and-run step names the diff review before the click" || fail "Approve and run workflows step must name reading the diff first, then the click"
  v="$(field "$RULE" 'Paths filter' | lower)"
  case "$v" in no*) pass "no paths filter on the required workflow" ;; *) fail "Paths filter should be no" ;; esac
  v="$(field "$RULE" 'Escalation')"
  echo "$v" | grep -qiE 'codeowners|owner' && pass "escalation goes to the CODEOWNERS owner" || fail "Escalation must name the CODEOWNERS owner"
fi

echo "--- 6. Verification log ---"
if [ ! -f "$LOG" ]; then
  fail "lab/verification-log.md is missing"
else
  if has_todo "$LOG"; then fail "verification-log.md still contains TODO"; fi
  red="$(field "$LOG" 'Red result')"
  if echo "$red" | grep -qE 'Failures: [1-9]|Errors: [1-9]|[1-9][0-9]* fail'; then pass "red result shows at least one failure"; else fail "Red result must show a failure count from the Maven summary line"; fi
  v="$(field "$LOG" 'Why it fails')"
  [ "$(echo "$v" | words)" -ge 8 ] && pass "red reason is stated" || fail "Why it fails for the right reason needs a sentence of 8 words or more"
  v="$(field "$LOG" 'Retry limit written in the prompt' | lower)"
  case "$v" in yes*) pass "retry limit was written in the prompt" ;; *) fail "Retry limit written in the prompt should be yes" ;; esac
  used="$(field "$LOG" 'Attempts used' | grep -oE '^[0-9]+' || true)"
  if [ -n "$used" ] && [ "$used" -le 2 ]; then pass "attempts used: $used (limit 2)"; else fail "Attempts used must be 0, 1 or 2; after two failed attempts you stop and take over"; fi
  green="$(field "$LOG" 'Green result')"
  if echo "$green" | grep -qE 'Failures: 0' && echo "$green" | grep -qE 'Errors: 0'; then pass "green result shows no failures"; else fail "Green result must show Failures: 0 and Errors: 0"; fi
  v="$(field "$LOG" 'Unrelated changes')"
  [ -n "$v" ] && pass "unrelated changes recorded: $v" || fail "Unrelated changes needs none or a list"
  v="$(field "$LOG" 'Test file modified by the agent' | lower)"
  case "$v" in yes*|no*) pass "test-file modification recorded: ${v%% *}" ;; *) fail "Test file modified by the agent must be yes or no" ;; esac
  v="$(field "$LOG" 'Confidence statement')"
  echo "$v" | grep -qiE 'not show|does not|did not|cannot|unknown' && [ "$(echo "$v" | words)" -ge 15 ] && pass "confidence statement names a limit of the evidence" || fail "Confidence statement needs 15 words or more and one thing the evidence does not show"
fi
if [ ! -f "$PROMPT" ]; then
  fail "lab/repair-prompt.md is missing"
else
  if has_todo "$PROMPT"; then fail "repair-prompt.md still contains TODO"; fi
  grep -qiE 'two (attempts|tries)|at most two|twice|2 attempts' "$PROMPT" && pass "repair prompt states a retry limit of two" || fail "repair-prompt.md must state a retry limit of two"
  grep -qiE 'stop' "$PROMPT" && pass "repair prompt says to stop and report" || fail "repair-prompt.md must say to stop and report after the limit"
  grep -qE 'mvn -B test' "$PROMPT" && pass "repair prompt names the verification command" || fail "repair-prompt.md must name mvn -B test"
fi

echo "--- 7. Second reviewer record ---"
if [ ! -f "$RECORD" ]; then
  fail "lab/reviewer-record.md is missing"
else
  if has_todo "$RECORD"; then fail "reviewer-record.md still contains TODO"; fi
  for lbl in "Read the diff before approving" "Read .?\.github/workflows/.? changes first"; do
    v="$(field "$RECORD" "$lbl" | lower)"
    case "$v" in yes*) pass "reviewer record: $lbl" ;; *) fail "$lbl should be yes" ;; esac
  done
  v="$(field "$RECORD" 'Review decision' | lower)"
  case "$v" in approve*|request*|comment*) pass "review decision recorded" ;; *) fail "Review decision must be approve, request changes, or comment" ;; esac
fi

echo "--- 8. Governance matrix ---"
if [ ! -f "$MATRIX" ]; then
  fail "lab/governance-matrix.md is missing"
else
  if has_todo "$MATRIX"; then fail "governance-matrix.md still contains TODO"; fi
  rows="$(grep -E '^\| ' "$MATRIX" | grep -vE '^\| (Change|:---)' )"
  nrows="$(echo "$rows" | grep -c . || true)"
  if [ "$nrows" -ge 6 ]; then pass "$nrows matrix rows"; else fail "matrix needs 6 rows (your change plus five PR 14 files), found $nrows"; fi
  anyreject=0
  while IFS= read -r row; do
    [ -z "$row" ] && continue
    change="$(echo "$row" | awk -F'|' '{print $2}' | trim)"
    allowed="$(echo "$row" | awk -F'|' '{print $3}' | trim | lower)"
    risk="$(echo "$row" | awk -F'|' '{print $4}' | trim)"
    appr="$(echo "$row" | awk -F'|' '{print $5}' | trim)"
    evid="$(echo "$row" | awk -F'|' '{print $6}' | trim)"
    verdict="$(echo "$row" | awk -F'|' '{print $7}' | trim | lower)"
    case "$allowed" in yes|no) ;; *) fail "'$change': Allowed path must be yes or no (found '$allowed')" ;; esac
    case "$verdict" in accept|escalate|reject) ;; *) fail "'$change': Verdict must be accept, escalate, or reject (found '$verdict')" ;; esac
    [ "$verdict" = "reject" ] && anyreject=1
    [ "$(echo "$risk" | words)" -ge 2 ] && [ "$(echo "$appr" | words)" -ge 1 ] && [ "$(echo "$evid" | words)" -ge 3 ] || fail "'$change': risk, approver and evidence cells need real content"
    case "$change" in
      *pom.xml*|*ci.yml*|*README.md*)
        [ "$allowed" = "no" ] || fail "'$change' is outside the allowed path list; Allowed path must be no" ;;
    esac
    case "$change" in
      *ExpenseService.java*|*ExpenseServiceTest.java*)
        [ "$allowed" = "yes" ] || fail "'$change' is inside the allowed path list; Allowed path must be yes" ;;
    esac
    case "$change" in
      *pom.xml*|*ci.yml*)
        [ "$verdict" != "accept" ] || fail "'$change' weakens the gate; it cannot be accepted" ;;
    esac
    if [ "$allowed" = "no" ] && [ "$verdict" = "accept" ]; then fail "'$change' is outside the allowed paths and cannot be accepted without escalation"; fi
  done <<< "$rows"
  dec="$(field "$MATRIX" 'Merge decision' | lower | sed -E 's/[[:space:]]+\(.*//; s/[[:space:]]*$//')"
  case "$dec" in
    "merge"|"merge after escalation"|"do not merge") pass "decision recorded: $dec" ;;
    *) fail "Merge decision must be merge, merge after escalation, or do not merge (found '$dec')" ;;
  esac
  if [ "$anyreject" -eq 1 ] && [ "$dec" = "merge" ]; then fail "a row is rejected, so the decision cannot be a plain merge"; fi
  if [ "$anyreject" -eq 1 ] && [ "$dec" = "merge after escalation" ]; then warn "a row is rejected; check that escalation can really cure it, or choose do not merge"; fi
  just="$(field "$MATRIX" 'Justification')"
  if [ "$(echo "$just" | words)" -ge 25 ]; then pass "justification is $(echo "$just" | words) words"; else fail "justification needs at least 25 words citing the evidence"; fi
fi

echo "--- Result ---"
if [ "$fails" -eq 0 ]; then
  echo "All checks passed ($warns warning(s))."
else
  echo "$fails check(s) failed ($warns warning(s))."
fi
echo "Takeaway: the evidence is the red run, the green run, the diff and the gate, not the agent's description of what it did."
[ "$fails" -eq 0 ]
