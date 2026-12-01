#!/usr/bin/env bash
# Demo - Verify Your Setup
# Day 1 - Session 0: Welcome, Course Intro and Setup
#
# Goal: Show that this machine builds and tests the sample project on JDK 21 with Maven.
#
# The script runs the real toolchain against the sample repository: it reads the JDK that
# java and Maven report, runs `mvn -q test`, and reads the JUnit 5 results Maven wrote to
# disk. It does not call Copilot. The last step (one prompt in Copilot Chat) is manual and
# is described in 00-verify-setup-runbook.md.
#
# No API key is needed. The first run needs network access to Maven Central.
#
# Run: bash day1/demos/00-verify-setup.sh [path-to-sample-repo]

set -u

REQUIRED_JAVA=21
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEFAULT_SAMPLE_REPO="$SCRIPT_DIR/../../../build-ai-agents-companion/sample-repo"
SAMPLE_REPO="${1:-$DEFAULT_SAMPLE_REPO}"

FAILURES=0

fail() {
  echo "FAIL: $1"
  FAILURES=$((FAILURES + 1))
}

section() {
  printf '\n--- %s ---\n\n' "$1"
}

check_tools_exist() {
  section "Step 1: Tools on the PATH"
  for tool in java mvn; do
    if command -v "$tool" >/dev/null 2>&1; then
      echo "found $tool at $(command -v "$tool")"
    else
      fail "$tool is not on the PATH"
    fi
  done
  if [ "$FAILURES" -ne 0 ]; then
    finish
  fi
}

check_jdk_versions() {
  section "Step 2: JDK reported by java and by Maven"
  local java_line java_major mvn_major
  java_line="$(java -version 2>&1 | head -1)"
  java_major="$(java -version 2>&1 | awk -F'"' '/version/ {print $2; exit}' | cut -d. -f1)"
  mvn_major="$(mvn -version 2>/dev/null | sed -n 's/^Java version: \([0-9]*\).*/\1/p' | head -1)"
  echo "java -version : $java_line"
  echo "mvn -version  : Java $mvn_major"
  [ "$java_major" = "$REQUIRED_JAVA" ] || fail "java reports $java_major, the course needs $REQUIRED_JAVA"
  [ "$mvn_major" = "$REQUIRED_JAVA" ] || fail "Maven runs on Java $mvn_major, the course needs $REQUIRED_JAVA"
}

build_and_test() {
  section "Step 3: mvn -q test in the sample repository"
  if [ ! -f "$SAMPLE_REPO/pom.xml" ]; then
    fail "no pom.xml in $SAMPLE_REPO (pass the sample repo path as the first argument)"
    return
  fi
  echo "project : $(cd "$SAMPLE_REPO" && pwd)"
  rm -rf "$SAMPLE_REPO/target/surefire-reports"
  if (cd "$SAMPLE_REPO" && mvn -q test); then
    echo "mvn -q test exited with 0"
  else
    fail "mvn -q test failed (read the compiler or test output above)"
  fi
}

read_test_results() {
  section "Step 4: JUnit 5 results Maven wrote to disk"
  if ls "$SAMPLE_REPO"/target/surefire-reports/*.txt >/dev/null 2>&1; then
    grep -h "Tests run" "$SAMPLE_REPO"/target/surefire-reports/*.txt
  else
    fail "no surefire reports found, so no tests ran"
  fi
}

print_manual_step() {
  section "Step 5: Manual, in VS Code"
  echo "1. Open the sample repository folder in VS Code (the folder, not one file)."
  echo "2. Open Copilot Chat and send one prompt, for example:"
  echo "   List the classes in com.example.expensetracker and name the test class for ExpenseService."
  echo "3. Open the Copilot status dashboard in the status bar and note your credit balance."
}

finish() {
  echo
  if [ "$FAILURES" -eq 0 ]; then
    echo "Takeaway: Java $REQUIRED_JAVA, Maven, and the JUnit 5 tests all ran here, so the build side of your setup is ready."
    exit 0
  fi
  echo "Takeaway: $FAILURES check(s) failed. Fix them now, before Session 1."
  exit 1
}

main() {
  check_tools_exist
  check_jdk_versions
  build_and_test
  read_test_results
  print_manual_step
  finish
}

main
