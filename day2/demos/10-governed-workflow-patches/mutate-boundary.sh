#!/usr/bin/env bash
# Demo 10 mutation: flips the strict comparison in largeExpenses to "at least".
# Usage, from the demo repository root:  bash mutate-boundary.sh on | off
# "on" changes "> 0" to ">= 0" in ExpenseService.java. "off" restores it.
set -eu
FILE="src/main/java/com/example/expensetracker/ExpenseService.java"
case "${1:-}" in
  on)  perl -pi -e 's/compareTo\(threshold\) > 0/compareTo(threshold) >= 0/' "$FILE" ;;
  off) perl -pi -e 's/compareTo\(threshold\) >= 0/compareTo(threshold) > 0/' "$FILE" ;;
  *)   echo "usage: bash mutate-boundary.sh on|off" >&2; exit 2 ;;
esac
grep -n 'compareTo(threshold)' "$FILE"
