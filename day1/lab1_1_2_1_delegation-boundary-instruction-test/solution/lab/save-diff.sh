#!/usr/bin/env bash
# Save the current Copilot change as a diff, print its numbers, and reset src/ and pom.xml.
#
# Run from the workspace root:
#   bash lab/save-diff.sh before    (after the first run, with no instruction file)
#   bash lab/save-diff.sh after     (after the second run, with your instruction file)
#
# The workspace must be a Git repository with a commit (see the README setup).
# Only src/ and pom.xml are saved and reset. Your .github and lab folders are kept.

set -euo pipefail

name="${1:-}"
case "$name" in
  before|after) ;;
  *) echo "Usage: bash lab/save-diff.sh before|after" >&2; exit 2 ;;
esac

out="lab/diffs/$name.diff"
mkdir -p lab/diffs
git add -N src pom.xml 2>/dev/null || true
git diff HEAD -- src pom.xml > "$out"

lines="$(grep -E '^[+-]' "$out" | grep -vE '^(\+\+\+|---)( |$)' | wc -l | tr -d ' ')"
files="$(grep -c '^diff --git' "$out" | tr -d ' ' || true)"
echo "Saved $out"
echo "Changed lines $name: $lines"
echo "Files touched $name: $files"
git diff HEAD --stat -- src pom.xml | sed 's/^/  /'

git reset -q
git checkout -q -- src pom.xml
git clean -fdq src
echo "Reset src/ and pom.xml to the last commit. Run mvn -q test to confirm the baseline."
