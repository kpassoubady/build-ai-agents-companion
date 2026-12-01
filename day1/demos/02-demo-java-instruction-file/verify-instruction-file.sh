#!/usr/bin/env bash
# Demo - Verify an Instruction File Against the Repository
# Day 1 - Session 2
#
# Goal: Show that every command and code name in an instruction file can be checked
# against the real repository, so the file contains nothing Copilot would repeat in error.
#
# The script copies the sample to a temp folder, runs each `mvn ...` command found in
# the file, and confirms each other backticked name exists in the sample's pom.xml or src.
# No API key needed. Needs JDK 21 and Maven.
#
# Run: bash day1/demos/02-demo-java-instruction-file/verify-instruction-file.sh
#   or: bash verify-instruction-file.sh <instruction-file> <sample-dir>

set -uo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
FILE="${1:-$HERE/copilot-instructions.java21-maven.md}"
SAMPLE="${2:-$HERE/../02-demo-instruction-effect/sample}"
MAX_LINES=60
PATTERN_TOKENS="shouldDoXWhenY"
fails=0

pass() { echo "  ok    $1"; }
fail() { echo "  FAIL  $1"; fails=$((fails + 1)); }

[ -f "$FILE" ] || { echo "No instruction file at $FILE" >&2; exit 2; }
[ -d "$SAMPLE" ] || { echo "No sample at $SAMPLE" >&2; exit 2; }
SAMPLE="$(cd "$SAMPLE" && pwd)"

echo "Instruction file: $FILE"
echo "--- Length ---"
lines=$(wc -l < "$FILE" | tr -d ' ')
if [ "$lines" -le "$MAX_LINES" ]; then pass "$lines lines (limit $MAX_LINES)"; else fail "$lines lines (limit $MAX_LINES)"; fi

echo "--- Java version ---"
if grep -q '<maven.compiler.release>21<' "$SAMPLE/pom.xml"; then
  pass "pom.xml sets maven.compiler.release 21"
else
  fail "pom.xml does not set maven.compiler.release 21"
fi

tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
cp -R "$SAMPLE/." "$tmp/"

echo "--- Commands (each one is run) ---"
cmds="$(grep -o '`mvn [^`]*`' "$FILE" | tr -d '`' | sort -u || true)"
if [ -z "$cmds" ]; then fail "no mvn command found in the file"; fi
while IFS= read -r cmd; do
  [ -n "$cmd" ] || continue
  if (cd "$tmp" && bash -c "$cmd" >/dev/null 2>&1); then pass "$cmd"; else fail "$cmd"; fi
done <<< "$cmds"

echo "--- Names (each one must exist in the repository) ---"
names="$(grep -o '`[^`]*`' "$FILE" | tr -d '`' | grep -v '^mvn ' | sort -u || true)"
while IFS= read -r tok; do
  [ -n "$tok" ] || continue
  if [[ " $PATTERN_TOKENS " == *" $tok "* ]]; then pass "$tok (naming pattern, not a code name)"; continue; fi
  # Whole-word match: a partial name such as "ExpenseSer" must not pass.
  if [ -e "$SAMPLE/$tok" ] || grep -rqwF -- "$tok" "$SAMPLE/pom.xml" "$SAMPLE/src"; then pass "$tok"; else fail "$tok not found"; fi
done <<< "$names"

echo "--- Result ---"
if [ "$fails" -eq 0 ]; then
  echo "All checks passed."
  echo "Takeaway: every command and name in this file was checked against the repository, so Copilot has nothing wrong to repeat."
else
  echo "$fails check(s) failed."
  echo "Takeaway: an unverified command or name in an instruction file is repeated with confidence, so fix or remove it."
fi
[ "$fails" -eq 0 ]
