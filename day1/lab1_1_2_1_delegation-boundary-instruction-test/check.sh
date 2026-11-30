#!/usr/bin/env bash
# Labs 1.1 and 2.1 - acceptance checks
# Day 1 - Session 2
#
# Goal: Verify that a workspace holds a classified task map, a delegation record, an
# instruction file with at least two rules, two saved diffs, and a comparison whose
# numbers match the diffs, and that the build still passes.
#
# Do not edit this script, and do not weaken the checks to get a pass.
# Needs JDK 21, Maven and Git. No API key.
#
# Run: bash check.sh <workspace-dir> [--quick]
#   e.g. bash check.sh start        (fails on purpose until you finish the lab)
#        bash check.sh solution     (passes)
#        bash check.sh ~/lab-1-1-2-1
# --quick skips the step that applies each saved diff to a temp copy and runs the tests.

set -uo pipefail

if [ $# -lt 1 ]; then
  echo "Usage: bash check.sh <workspace-dir> [--quick]" >&2
  exit 2
fi

HERE="$(cd "$(dirname "$0")" && pwd)"
TARGET="$1"
QUICK=0
[ "${2:-}" = "--quick" ] && QUICK=1
case "$TARGET" in
  /*|~*) DIR="$TARGET" ;;
  *) if [ -d "$PWD/$TARGET" ]; then DIR="$PWD/$TARGET"; else DIR="$HERE/$TARGET"; fi ;;
esac
[ -d "$DIR" ] || { echo "No such folder: $TARGET" >&2; exit 2; }
DIR="$(cd "$DIR" && pwd)"

INSTR="$DIR/.github/copilot-instructions.md"
CLASS="$DIR/lab/classification.md"
RECORD="$DIR/lab/delegation-record.md"
COMPARE="$DIR/lab/comparison.md"
BEFORE="$DIR/lab/diffs/before.diff"
AFTER="$DIR/lab/diffs/after.diff"
fails=0
warns=0

pass() { echo "  ok    $1"; }
fail() { echo "  FAIL  $1"; fails=$((fails + 1)); }
warn() { echo "  warn  $1"; warns=$((warns + 1)); }
lower() { tr '[:upper:]' '[:lower:]'; }
trim() { sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//'; }
words() { wc -w | tr -d ' '; }
changed_lines() { grep -E '^[+-]' "$1" | grep -vE '^(\+\+\+|---)( |$)' | wc -l | tr -d ' '; }
files_touched() { grep -c '^diff --git' "$1" | tr -d ' '; }
touched_list() { grep '^diff --git' "$1" | awk '{print $4}' | sort -u; }
added_lines() { grep -E '^\+' "$1" | grep -vE '^\+\+\+( |$)' | sed -E 's/^\+[[:space:]]*//; s/[[:space:]]*$//'; }
added_test_names() {
  awk '/^diff --git/ { intest = ($0 ~ / b\/src\/test\//) }
       intest && /^\+/ && match($0, /void[ \t]+[A-Za-z0-9_]+[ \t]*\(/) {
         s = substr($0, RSTART, RLENGTH); gsub(/void[ \t]+|[ \t]*\(/, "", s); print s }' "$1" | sort -u
}
field() { grep -iE "^- $2:" "$1" | head -1 | sed -E "s/^- [^:]+:[[:space:]]*//" | trim; }
has_todo() { grep -q 'TODO' "$1"; }

echo "Workspace: $DIR"

echo "--- 1. Build ---"
if (cd "$DIR" && mvn -q test >/dev/null 2>&1); then pass "mvn -q test passes"; else fail "mvn -q test fails in the workspace"; fi

echo "--- 2. Instruction file ---"
if [ ! -f "$INSTR" ]; then
  fail ".github/copilot-instructions.md is missing"
else
  if has_todo "$INSTR"; then fail "instruction file still contains TODO"; fi
  rules=0
  short=0
  while IFS= read -r line; do
    text="$(echo "$line" | sed -E 's/^[[:space:]]*([-*]|[0-9]+\.)[[:space:]]+//')"
    rules=$((rules + 1))
    [ "$(echo "$text" | words)" -ge 4 ] || short=$((short + 1))
  done < <(grep -E '^[[:space:]]*([-*]|[0-9]+\.)[[:space:]]+' "$INSTR")
  if [ "$rules" -ge 2 ]; then pass "$rules rules found (at least 2)"; else fail "found $rules rules, need at least 2 bullet or numbered lines"; fi
  if [ "$short" -eq 0 ] && [ "$rules" -ge 2 ]; then pass "every rule has at least 4 words"; else [ "$rules" -ge 2 ] && fail "$short rule(s) shorter than 4 words, make them specific"; fi
  n="$(wc -l < "$INSTR" | tr -d ' ')"
  if [ "$n" -le 60 ]; then pass "$n lines (limit 60)"; else fail "$n lines, trim to 60 or fewer"; fi
  if grep -qiE 'best practices|clean code' "$INSTR"; then warn "vague phrase found (best practices, clean code); a diff cannot confirm it"; fi
fi

echo "--- 3. Part A classification ---"
if [ ! -f "$CLASS" ]; then
  fail "lab/classification.md is missing"
else
  if has_todo "$CLASS"; then fail "classification.md still contains TODO"; fi
  good=0
  for i in 1 2 3 4 5 6 7 8 9 10; do
    row="$(grep -E "^\| *T$i *\|" "$CLASS" | head -1)"
    cls="$(echo "$row" | awk -F'|' '{print $3}' | trim | lower)"
    why="$(echo "$row" | awk -F'|' '{print $4}' | trim)"
    case "$cls" in
      agent-only|human-only|collaborative)
        if [ "$(echo "$why" | words)" -ge 4 ]; then good=$((good + 1)); else fail "T$i reason has fewer than 4 words"; fi ;;
      *) fail "T$i classification must be agent-only, human-only, or collaborative (found: '$cls')" ;;
    esac
  done
  [ "$good" -eq 10 ] && pass "all ten tasks classified with a reason"
fi

echo "--- 4. Delegation record ---"
if [ ! -f "$RECORD" ]; then
  fail "lab/delegation-record.md is missing"
else
  if has_todo "$RECORD"; then fail "delegation-record.md still contains TODO"; fi
  tid="$(field "$RECORD" 'Task ID' | tr -d ' ' | tr '[:lower:]' '[:upper:]')"
  if [[ "$tid" =~ ^T([1-9]|10)$ ]]; then
    pass "delegated task $tid"
    if [ -f "$CLASS" ]; then
      cls="$(grep -E "^\| *$tid *\|" "$CLASS" | head -1 | awk -F'|' '{print $3}' | trim | lower)"
      if [ "$cls" = "agent-only" ]; then pass "$tid is classified agent-only, so it was safe to delegate"; else fail "$tid is classified '$cls'; delegate a task you classified agent-only"; fi
    fi
  else
    fail "Task ID must be T1 to T10 (found: '$tid')"
  fi
  decisions=0
  while IFS= read -r row; do
    d="$(echo "$row" | awk -F'|' '{print $4}' | trim | lower)"
    case "$d" in approved*|changed*|rejected*) decisions=$((decisions + 1)) ;; esac
  done < <(grep -E '^\| *[0-9]+ *\|' "$RECORD")
  if [ "$decisions" -ge 2 ]; then pass "$decisions decision points recorded"; else fail "record at least 2 decision points (approved, changed, or rejected), found $decisions"; fi
  res="$(grep -E '^- Result of `mvn -q test`:' "$RECORD" | head -1 | sed -E 's/^[^:]+:[[:space:]]*//')"
  if echo "$res" | grep -qiE 'pass|fail|error|success'; then pass "verification reports the mvn -q test result"; else fail "Verification must state whether mvn -q test passed or failed"; fi
fi

echo "--- 5. Saved diffs ---"
diffs_ok=1
for f in "$BEFORE" "$AFTER"; do
  name="$(basename "$f")"
  if [ ! -s "$f" ]; then fail "lab/diffs/$name is missing or empty"; diffs_ok=0; continue; fi
  if ! grep -q '^+++ b/src/' "$f"; then fail "$name does not change anything under src/"; diffs_ok=0; continue; fi
  chk="$(mktemp -d)"
  rsync -a --exclude target --exclude .git "$DIR/" "$chk/"
  if (cd "$chk" && git apply --check "$f" >/dev/null 2>&1); then pass "$name applies cleanly to the workspace"; else fail "$name does not apply to the workspace; save diffs with lab/save-diff.sh"; diffs_ok=0; fi
  rm -rf "$chk"
done
if [ "$diffs_ok" -eq 1 ]; then
  if cmp -s "$BEFORE" "$AFTER"; then fail "before.diff and after.diff are identical"; fi
  if [ "$QUICK" -eq 0 ]; then
    for f in "$BEFORE" "$AFTER"; do
      name="$(basename "$f")"
      tmp="$(mktemp -d)"
      rsync -a --exclude target --exclude .git "$DIR/" "$tmp/"
      if (cd "$tmp" && git apply "$f" >/dev/null 2>&1 && mvn -q test >/dev/null 2>&1); then
        pass "$name builds and passes mvn -q test on a temp copy"
      else
        warn "$name does not pass mvn -q test on a temp copy; say so in your comparison"
      fi
      rm -rf "$tmp"
    done
  fi
fi

echo "--- 6. Measurable difference ---"
if [ "$diffs_ok" -eq 1 ]; then
  bl="$(changed_lines "$BEFORE")"; al="$(changed_lines "$AFTER")"
  bf="$(files_touched "$BEFORE")"; af="$(files_touched "$AFTER")"
  echo "  before: $bl changed lines, $bf files; after: $al changed lines, $af files"
  echo "  files only in before: $(comm -23 <(touched_list "$BEFORE") <(touched_list "$AFTER") | tr '\n' ' ')"
  echo "  files only in after:  $(comm -13 <(touched_list "$BEFORE") <(touched_list "$AFTER") | tr '\n' ' ')"
  echo "  test names before: $(added_test_names "$BEFORE" | tr '\n' ' ')"
  echo "  test names after:  $(added_test_names "$AFTER" | tr '\n' ' ')"
  if [ "$bl" != "$al" ] || [ "$bf" != "$af" ] || ! diff -q <(touched_list "$BEFORE") <(touched_list "$AFTER") >/dev/null || ! diff -q <(added_test_names "$BEFORE") <(added_test_names "$AFTER") >/dev/null; then
    pass "the two runs differ in size, files touched, or test names"
  else
    fail "no measurable difference; sharpen a rule so a diff can confirm it, then rerun the after step"
  fi
  # Rule evidence: a size difference alone also appears between two identical runs.
  # Require one named rule and one added line that only the "after" run contains.
  if [ -f "$COMPARE" ]; then
    rule="$(field "$COMPARE" 'Rule tested' | sed -E 's/[.,;:]+$//' | tr -d '`' | trim)"
    ev="$(field "$COMPARE" 'Evidence line' | trim)"
    if [ -z "$rule" ] || echo "$rule" | grep -q 'TODO'; then
      fail "comparison.md needs 'Rule tested:' with the exact text of one rule from your instruction file"
    elif [ "$(echo "$rule" | words)" -lt 4 ]; then
      fail "'Rule tested' must be at least 4 words, copied from your instruction file"
    elif [ -f "$INSTR" ] && tr -d '`' < "$INSTR" | grep -qiF -- "$rule"; then
      pass "'Rule tested' appears in the instruction file"
    else
      fail "'Rule tested' is not found in .github/copilot-instructions.md; copy the rule text exactly"
    fi
    if [ -z "$ev" ] || echo "$ev" | grep -q 'TODO'; then
      fail "comparison.md needs 'Evidence line:' with one added line from after.diff that this rule caused"
    elif [ "${#ev}" -lt 12 ]; then
      fail "'Evidence line' is too short to be specific; copy a whole added line from after.diff"
    elif ! added_lines "$AFTER" | grep -qxF -- "$ev"; then
      fail "'Evidence line' is not an added line in after.diff; copy it without the leading + sign"
    elif added_lines "$BEFORE" | grep -qxF -- "$ev"; then
      fail "'Evidence line' also appears in before.diff, so the rule did not cause it; pick a line only the after run added"
    else
      pass "'Evidence line' is added in after.diff and absent from before.diff (consistent with the rule; one run still cannot prove it)"
    fi
  fi
else
  fail "cannot compare runs until both diffs are saved"
fi

echo "--- 7. Comparison ---"
if [ ! -f "$COMPARE" ]; then
  fail "lab/comparison.md is missing"
else
  if has_todo "$COMPARE"; then fail "comparison.md still contains TODO"; fi
  if [ "$diffs_ok" -eq 1 ]; then
    for pair in "Changed lines before:$(changed_lines "$BEFORE")" "Changed lines after:$(changed_lines "$AFTER")" \
                "Files touched before:$(files_touched "$BEFORE")" "Files touched after:$(files_touched "$AFTER")"; do
      label="${pair%%:*}"; expected="${pair##*:}"
      got="$(field "$COMPARE" "$label" | tr -d ' ')"
      if [ "$got" = "$expected" ]; then pass "$label = $expected"; else fail "$label should be $expected (found: '$got')"; fi
    done
  fi
  para="$(awk '/^## Comparison/ {on=1; next} /^## / {on=0} on' "$COMPARE")"
  n="$(echo "$para" | words)"
  if echo "$para" | grep -q 'TODO'; then
    fail "the comparison paragraph still contains TODO"
  elif [ "$n" -ge 40 ] && [ "$n" -le 220 ]; then pass "comparison paragraph is $n words"; else fail "comparison paragraph is $n words; write one paragraph of 40 to 220 words"; fi
  if [ "$(echo "$para" | sed '/^[[:space:]]*$/d' | wc -l | tr -d ' ')" -gt 12 ]; then warn "the comparison looks longer than one paragraph"; fi
fi

echo "--- Result ---"
if [ "$fails" -eq 0 ]; then
  echo "All checks passed ($warns warning(s))."
else
  echo "$fails check(s) failed ($warns warning(s))."
fi
echo "Takeaway: the evidence is the saved diffs and the build, not Copilot's description of what it did."
[ "$fails" -eq 0 ]
