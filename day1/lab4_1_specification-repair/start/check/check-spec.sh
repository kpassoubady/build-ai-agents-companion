#!/usr/bin/env bash
# Lab 4.1 acceptance checks for the Top Expenses specification.
# Run from the snapshot root (start/ or solution/):  bash check/check-spec.sh
# Do not edit this script or the tests to obtain a pass.
set -u

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SPEC="$ROOT/docs/specs/top-expenses-spec.md"
PLAN="$ROOT/docs/specs/top-expenses-plan.md"
SCORE="$ROOT/docs/specs/top-expenses-plan-score.md"
fails=0

pass() { echo "PASS  $1"; }
fail() { echo "FAIL  $1"; fails=$((fails + 1)); }

# Print the body of the "## <heading-regex>" section of a file.
section() {
  awk -v h="$2" '$0 ~ ("^## " h) {on=1; next} /^## / {on=0} on' "$1"
}

# Print "<criterion-number> <score>" for each table row in a score-sheet section.
rows() {
  section "$SCORE" "$1" | awk -F'|' '$2 ~ /^ *[0-9]+ *$/ {gsub(/ /,"",$2); gsub(/ /,"",$5); print $2 " " $5}'
}

echo "Lab 4.1 checks in $ROOT"

# 1. Specification file
if [ ! -f "$SPEC" ]; then
  fail "1. docs/specs/top-expenses-spec.md exists"
  echo "Result: $fails check(s) failed"
  exit 1
fi
pass "1. docs/specs/top-expenses-spec.md exists"

# 2. No template placeholders left
if grep -q 'TODO' "$SPEC"; then
  fail "2. specification has no TODO placeholders ($(grep -c 'TODO' "$SPEC") line(s) still contain TODO)"
else
  pass "2. specification has no TODO placeholders"
fi

# 3. Required sections
missing=""
for h in "Goal" "Constraints" "Acceptance criteria" "Verification" "Stop conditions" "Revision log"; do
  grep -q "^## $h" "$SPEC" || missing="$missing [$h]"
done
if [ -n "$missing" ]; then
  fail "3. required sections present (missing:$missing)"
else
  pass "3. required sections present"
fi

# 4. Numbered acceptance criteria, consecutive from 1, at least three
crit="$(section "$SPEC" "Acceptance criteria" | grep -E '^[0-9]+\. ' || true)"
count=0
[ -n "$crit" ] && count="$(printf '%s\n' "$crit" | wc -l | tr -d ' ')"
if [ "$count" -lt 3 ]; then
  fail "4. at least 3 numbered acceptance criteria (found $count)"
elif printf '%s\n' "$crit" | sed -E 's/^([0-9]+)\..*/\1/' | awk '$1 != NR {bad=1} END {exit bad}'; then
  pass "4. $count numbered acceptance criteria, numbered 1 to $count"
else
  fail "4. acceptance criteria are numbered consecutively from 1"
fi

# 5. Criteria are checkable: no vague words
if printf '%s\n' "$crit" | grep -Eiqw '(correctly|properly|work|works|fast|good|nice|appropriate|etc)'; then
  fail "5. criteria avoid vague words (correctly, properly, works, fast, good, nice, appropriate, etc)"
else
  pass "5. criteria avoid vague words"
fi

# 6. Verification command must be able to detect the feature: it names the new test class
#    and it is RED on the unmodified repository, for the right reason.
#    A plain 'mvn -q test' is green before any work, so it cannot detect a missing feature.
cmd="$(section "$SPEC" "Verification" | grep -o '`[^`]*`' | head -1 | tr -d '`')"
if [ -z "$cmd" ]; then
  fail "6. verification command in backticks under '## Verification'"
elif ! printf '%s' "$cmd" | grep -Eq '^(mvn|\./mvnw) [A-Za-z0-9 :._=#,/-]*$' || ! printf '%s' "$cmd" | grep -Eq '(test|verify)'; then
  fail "6. verification command must be a plain 'mvn ... test' or 'verify' command (found: $cmd)"
elif ! printf '%s' "$cmd" | grep -Eiq -- '-Dtest=[A-Za-z0-9_.]*TopExpenses[A-Za-z0-9_.]*( |$)'; then
  fail "6. verification command must name the test class for this feature, such as 'mvn -q test -Dtest=ExpenseServiceTopExpensesTest' (found: $cmd)"
else
  out="$(mktemp)"
  if (cd "$ROOT" && bash -c "$cmd") >"$out" 2>&1; then
    fail "6. verification command is green before any work, so it cannot detect the feature: $cmd (name a test class that does not exist yet)"
  elif grep -Eiq 'no tests matching pattern|no tests were executed|there are test failures|Tests run:.*(Failures: [1-9]|Errors: [1-9])' "$out"; then
    pass "6. verification command is red before the work, for the right reason: $cmd"
  else
    fail "6. verification command failed for another reason, not a missing or failing test: $cmd (last output below)"
    tail -n 8 "$out"
  fi
  rm -f "$out"
fi

# 7. Stop conditions written
stop="$(section "$SPEC" "Stop conditions" | grep -E '^- ' || true)"
if [ -n "$stop" ]; then
  pass "7. at least one stop condition"
else
  fail "7. at least one stop condition as a '- ' bullet"
fi

# 8. One revision recorded
if grep -Eq '^- v2:' "$SPEC"; then
  pass "8. revision log has a '- v2:' entry"
else
  fail "8. revision log needs a '- v2:' entry after you score the plan"
fi

# 9. Plan captured
if [ -f "$PLAN" ] && ! grep -q 'TODO' "$PLAN" && [ "$(grep -c '[^[:space:]]' "$PLAN")" -ge 5 ]; then
  pass "9. plan saved in docs/specs/top-expenses-plan.md"
else
  fail "9. plan saved in docs/specs/top-expenses-plan.md (at least 5 non-blank lines, no TODO)"
fi

# 10. Score sheet: round 1 scored, round 2 covers every criterion in the final specification
if [ ! -f "$SCORE" ] || grep -q 'TODO' "$SCORE"; then
  fail "10. score sheet docs/specs/top-expenses-plan-score.md completed (no TODO)"
else
  r1="$(rows 'Round 1')"
  r1n=0
  [ -n "$r1" ] && r1n="$(printf '%s\n' "$r1" | wc -l | tr -d ' ')"
  bad1="$(printf '%s\n' "$r1" | awk 'NF && $2 !~ /^[012]$/')"
  if [ "$r1n" -ge 3 ] && [ -z "$bad1" ]; then
    pass "10a. round 1 scores $r1n criteria with 0, 1, or 2"
  else
    fail "10a. round 1 needs at least 3 scored rows, each scored 0, 1, or 2"
  fi
  r2="$(rows 'Round 2')"
  gap=""
  i=1
  while [ "$i" -le "$count" ]; do
    s="$(printf '%s\n' "$r2" | awk -v n="$i" '$1 == n {print $2}' | head -1)"
    case "$s" in 0|1|2) ;; *) gap="$gap $i" ;; esac
    i=$((i + 1))
  done
  if [ "$count" -ge 3 ] && [ -z "$gap" ]; then
    pass "10b. round 2 scores every one of the $count criteria in the final specification"
  else
    fail "10b. round 2 must score every criterion in the final spec (no score for:${gap:- all})"
  fi
fi

echo
if [ "$fails" -eq 0 ]; then
  echo "Result: all checks passed"
  exit 0
fi
echo "Result: $fails check(s) failed"
exit 1
