#!/usr/bin/env bash
# Day 2 - Session 6 demo: check a custom agent file against the four-part template.
# Usage: bash day2/demos/06-check-agent-file.sh [path-to-agent-file]
# Default path: .github/agents/java-test-reviewer.agent.md (run from the demo copy).
# Tip: run it on day2/demos/06-custom-agent-reference/java-test-reviewer.agent.md to see PASS output.
# Offline. Checks the file text only; it does not prove what Copilot actually applied.
# Check the tool activity in Chat for that.

FILE="${1:-.github/agents/java-test-reviewer.agent.md}"
FAIL=0

pass() { echo "PASS  $1"; }
fail() { echo "FAIL  $1"; FAIL=1; }

if [ ! -f "$FILE" ]; then
  echo "FAIL  file not found: $FILE"
  exit 1
fi

# Frontmatter is the text between the first two --- lines.
FM=$(awk '/^---[[:space:]]*$/ {n++; next} n==1 {print}' "$FILE")

echo "$FM" | grep -q '^description:' && pass "description present" || fail "description missing"
echo "$FM" | grep -q '^tools:' && pass "tools present" || fail "tools missing (omitting it grants all tools)"

# Narrow tool set: only read and search are allowed in this reviewer.
TOOLS=$(echo "$FM" | sed -n '/^tools:/,/^[a-z-]*:/p' | grep -oE "execute|edit|agent|web|todo|\*|read|search")
BAD=$(echo "$TOOLS" | grep -Ev '^(read|search)$' | sort -u | tr '\n' ' ')
if [ -z "$BAD" ] && [ -n "$TOOLS" ]; then
  pass "tools limited to read and search"
else
  fail "tools include more than read and search: ${BAD:-none found}"
fi

# Fields that belong to the Local harness or are deprecated.
LOCAL=0
for field in handoffs agents argument-hint target infer; do
  if echo "$FM" | grep -q "^$field:"; then
    LOCAL=1
    fail "frontmatter field '$field' is Local-harness-only, deprecated, or out of scope here"
  fi
done
[ "$LOCAL" -eq 0 ] && pass "no handoffs, agents, argument-hint, target, or infer"

grep -qi '^## Boundaries' "$FILE" && pass "Boundaries section present" || fail "Boundaries section missing"
grep -qi '^## Output Format' "$FILE" && pass "Output Format section present" || fail "Output Format section missing"

echo
if [ "$FAIL" -eq 0 ]; then echo "RESULT: PASS"; else echo "RESULT: FAIL"; fi
exit "$FAIL"
