#!/usr/bin/env bash
# Lab 3.1 acceptance checks for an AGENTS.md context contract.
#
# Run from this folder:
#   bash check.sh start        (the broken snapshot, expected to FAIL)
#   bash check.sh solution     (the corrected snapshot, expected to PASS)
#   bash check.sh start --maven   also runs "mvn -q test" in that folder
#
# Do not edit this script to get a pass. The checks are the contract.

set -u

TARGET="${1:-start}"
RUN_MAVEN="${2:-}"
MAX_LINES=60
MAX_WORDS=400
EARLY_LINES=25

AGENTS="$TARGET/AGENTS.md"
INSTR="$TARGET/.github/copilot-instructions.md"
BRIEF="$TARGET/REPOSITORY-BRIEF.md"

FAILS=0
pass() { echo "PASS  $1"; }
fail() { echo "FAIL  $1"; [ -n "${2:-}" ] && echo "      $2"; FAILS=$((FAILS + 1)); }

for f in "$AGENTS" "$INSTR" "$BRIEF"; do
  if [ ! -f "$f" ]; then
    echo "FAIL  missing file: $f (run from the lab folder: bash check.sh start)"
    exit 2
  fi
done

echo "Checking $AGENTS"
echo

# 1. Under one page
LINES=$(wc -l < "$AGENTS" | tr -d ' ')
WORDS=$(wc -w < "$AGENTS" | tr -d ' ')
if [ "$LINES" -le "$MAX_LINES" ] && [ "$WORDS" -le "$MAX_WORDS" ]; then
  pass "under one page ($LINES lines, $WORDS words; limits $MAX_LINES and $MAX_WORDS)"
else
  fail "under one page" "$LINES lines, $WORDS words; limits $MAX_LINES lines and $MAX_WORDS words"
fi

# 2. No transient task text
TRANSIENT='issue ?#?[0-9]+|#[0-9]+|\b(todo|fixme|tbd|wip)\b|current task|this sprint|\b(mon|tues|wednes|thurs|fri|satur|sun)day|before the (demo|release)'
HITS=$(grep -n -i -E "$TRANSIENT" "$AGENTS" || true)
if [ -z "$HITS" ]; then
  pass "no transient task text"
else
  fail "no transient task text" "found task-specific lines:"
  echo "$HITS" | sed 's/^/        /'
fi

# 3. Build command from the brief is present and early
BUILD_CMD=$(grep -i 'build and test command' "$BRIEF" | grep -o '`[^`]*`' | head -1 | tr -d '`')
if [ -z "$BUILD_CMD" ]; then
  fail "build command" "could not read the build command from $BRIEF"
elif ! grep -F -q -- "$BUILD_CMD" "$AGENTS"; then
  fail "build command present" "AGENTS.md never states \`$BUILD_CMD\`"
else
  FIRST=$(grep -n -F -- "$BUILD_CMD" "$AGENTS" | head -1 | cut -d: -f1)
  if [ "$FIRST" -le "$EARLY_LINES" ]; then
    pass "build command \`$BUILD_CMD\` present and early (line $FIRST)"
  else
    fail "build command early" "\`$BUILD_CMD\` first appears on line $FIRST; move it above line $EARLY_LINES"
  fi
fi

# 4. No contradiction with .github/copilot-instructions.md
CONFLICTS=""
if grep -q -i -E 'do not add new dependencies' "$INSTR"; then
  # An allowing line is any line naming a test library or "add ... librar/dependenc"
  # that is not itself a prohibition.
  ALLOW=$(grep -n -i -E 'assertj|mockito|hamcrest|add .*(librar|dependenc)' "$AGENTS" \
          | grep -v -i -E "\b(do not|don't|never|without approval|no new)\b" || true)
  [ -n "$ALLOW" ] && CONFLICTS="$CONFLICTS
$ALLOW   <- permits dependencies, but copilot-instructions.md forbids new ones"
fi
if grep -q -i 'junit 5' "$INSTR" "$BRIEF"; then
  OLD=$(grep -n -i -E 'junit ?4|testng' "$AGENTS" || true)
  [ -n "$OLD" ] && CONFLICTS="$CONFLICTS
$OLD   <- names a test framework other than JUnit 5"
fi
if [ -z "$CONFLICTS" ]; then
  pass "no contradiction with .github/copilot-instructions.md"
else
  fail "no contradiction with .github/copilot-instructions.md" "conflicting lines (delete them, do not reword):"
  echo "$CONFLICTS" | sed '/^$/d; s/^/        /'
fi

# 5. Tests are untouched
TESTS=$(grep -r -c '@Test' "$TARGET/src/test" | awk -F: '{s+=$2} END {print s+0}')
DISABLED=$(grep -r -c '@Disabled' "$TARGET/src/test" | awk -F: '{s+=$2} END {print s+0}')
if [ "$TESTS" -ge 6 ] && [ "$DISABLED" -eq 0 ]; then
  pass "tests untouched ($TESTS @Test, none disabled)"
else
  fail "tests untouched" "$TESTS @Test found (need at least 6), $DISABLED @Disabled found (need 0)"
fi

# 6. Optional baseline build
if [ "$RUN_MAVEN" = "--maven" ]; then
  if (cd "$TARGET" && mvn -q test) >/dev/null 2>&1; then
    pass "baseline: mvn -q test passes in $TARGET"
  else
    fail "baseline: mvn -q test" "run it in $TARGET to see the failure"
  fi
fi

echo
if [ "$FAILS" -eq 0 ]; then
  echo "RESULT: all checks passed."
  exit 0
fi
echo "RESULT: $FAILS check(s) failed."
exit 1
