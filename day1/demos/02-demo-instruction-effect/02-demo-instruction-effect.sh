#!/usr/bin/env bash
# Demo - Same Request, One Added Rule
# Day 1 - Session 2
#
# Goal: Show, from the Git diff and a real Maven build, how one added instruction
# rule changed what Copilot produced for an identical request.
#
# Helper for the Copilot live demo in RUNBOOK.md. It prepares a workspace, swaps the
# instruction file, measures each Copilot run, and saves and resets between runs.
# No API key needed. Needs git, JDK 21 and Maven. Copilot itself runs in VS Code.
#
# Run: bash day1/demos/02-demo-instruction-effect/02-demo-instruction-effect.sh prepare ~/expense-demo-2

set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
SAMPLE="$HERE/sample"
WEAK="$HERE/instructions/weak-copilot-instructions.md"
RULE="$HERE/instructions/rule-added-copilot-instructions.md"
TEST_NAME_PATTERN='^should[A-Z][A-Za-z0-9]*When[A-Z][A-Za-z0-9]*$'
GIT=(git -c user.name=demo -c user.email=demo@example.com)

usage() {
  cat <<USAGE
Usage:
  $0 prepare <workspace>          copy the sample, commit it with the WEAK instruction file
  $0 instructions <workspace> weak|rule   swap .github/copilot-instructions.md and commit it
  $0 check <workspace>            measure the uncommitted Copilot change
  $0 save <workspace> <label>     save the change as a patch, then reset to the last commit
USAGE
  exit 2
}

extract_tests() {
  awk '/@(Test|ParameterizedTest)/ { t = 1 }
       t && match($0, /void[ \t]+[A-Za-z0-9_]+[ \t]*\(/) {
         s = substr($0, RSTART, RLENGTH); gsub(/void[ \t]+|[ \t]*\(/, "", s); print s; t = 0 }'
}

baseline_tests() {
  git ls-tree -r HEAD --name-only -- src/test | while read -r f; do git show "HEAD:$f"; done | extract_tests | sort -u
}

current_tests() {
  find src/test -name '*.java' -print0 | xargs -0 cat | extract_tests | sort -u
}

cmd_prepare() {
  local ws="${1:?workspace path}"
  if [ -e "$ws" ] && [ -n "$(ls -A "$ws" 2>/dev/null)" ]; then
    echo "Refusing to use non-empty $ws" >&2; exit 1
  fi
  mkdir -p "$ws/.github"
  cp -R "$SAMPLE/." "$ws/"
  cp "$WEAK" "$ws/.github/copilot-instructions.md"
  ( cd "$ws" && git init -q && git add -A && "${GIT[@]}" commit -q -m "baseline with weak instructions" )
  echo "Prepared $ws (weak instruction file committed). Open it in VS Code."
  ( cd "$ws" && mvn -q test && echo "Baseline: mvn -q test passed (6 tests)" )
}

cmd_instructions() {
  local ws="${1:?workspace path}" which="${2:?weak or rule}"
  case "$which" in
    weak) cp "$WEAK" "$ws/.github/copilot-instructions.md" ;;
    rule) cp "$RULE" "$ws/.github/copilot-instructions.md" ;;
    *) usage ;;
  esac
  ( cd "$ws" && git add -A && "${GIT[@]}" commit -q --allow-empty -m "instructions: $which" )
  echo "Instruction file is now: $which"
}

cmd_check() {
  local ws="${1:?workspace path}"
  cd "$ws"
  git add -N src pom.xml 2>/dev/null || true
  echo "--- Files changed ---"
  git diff --stat HEAD | sed 's/^/  /'
  echo "--- Test methods added ---"
  local added total=0 ok=0 name
  added="$(comm -13 <(baseline_tests) <(current_tests) || true)"
  if [ -z "$added" ]; then echo "  (none)"; fi
  for name in $added; do
    total=$((total + 1))
    if [[ "$name" =~ $TEST_NAME_PATTERN ]]; then ok=$((ok + 1)); echo "  match     $name"; else echo "  no match  $name"; fi
  done
  echo "  $ok of $total new test names follow shouldDoXWhenY"
  echo "--- Architecture checks ---"
  if git diff --quiet HEAD -- src/main/java/com/example/expensetracker/ExpenseRepository.java; then
    echo "  ExpenseRepository.java unchanged"
  else
    echo "  ExpenseRepository.java CHANGED"
  fi
  if git diff --quiet HEAD -- pom.xml; then echo "  pom.xml unchanged"; else echo "  pom.xml CHANGED"; fi
  echo "--- Build ---"
  if mvn -q test; then echo "  mvn -q test passed"; else echo "  mvn -q test FAILED"; fi
  echo "Takeaway: compare this report before and after the rule; the request was identical, only the instruction file differed."
}

cmd_save() {
  local ws="${1:?workspace path}" label="${2:?label}"
  cd "$ws"
  git add -N src pom.xml 2>/dev/null || true
  mkdir -p "$ws/../demo-runs"
  git diff HEAD > "$ws/../demo-runs/$label.patch"
  git reset -q && git checkout -q -- . && git clean -fdq src
  echo "Saved $(cd "$ws/../demo-runs" && pwd)/$label.patch and reset the workspace to the last commit."
}

[ $# -ge 1 ] || usage
sub="$1"; shift
case "$sub" in
  prepare) cmd_prepare "$@" ;;
  instructions) cmd_instructions "$@" ;;
  check) cmd_check "$@" ;;
  save) cmd_save "$@" ;;
  *) usage ;;
esac
