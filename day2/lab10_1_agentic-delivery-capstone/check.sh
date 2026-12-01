#!/usr/bin/env bash
# Lab 10.1 automatable checks for a delivery packet and the change behind it.
#
# Run from this folder:
#   bash check.sh start               the unfinished snapshot, expected to FAIL
#   bash check.sh solution            the finished snapshot, expected to PASS
#   bash check.sh solution --maven    also runs mvn and the probe, then compares the results with the packet
#   bash check.sh ../my-work --maven  your own working copy
#
# CI is a take-home step: "not run" is an accepted CI status, and a plain approve then needs passed CI (use approve with follow-ups).
# These checks cover what a script can verify. Judgment (is the plan good, is the recommendation wise)
# is scored with rubric.md. Do not edit this script to get a pass. The checks are the contract.

set -u

TARGET="${1:-start}"
RUN_MAVEN=""
LOGDIR="$(mktemp -d)"
[ "${2:-}" = "--maven" ] && RUN_MAVEN=1

PACKET="$TARGET/packet/delivery-packet.md"
ISSUE="$TARGET/issue/agent-ready-issue.md"
PLAN="$TARGET/docs/agent-plan.md"
AGENTS="$TARGET/AGENTS.md"
INSTR="$TARGET/.github/copilot-instructions.md"
SENSITIVE='4417'
SERVICE='src/main/java/com/example/expensetracker/ExpenseService.java'

CHECKS=0
FAILS=0
pass() { CHECKS=$((CHECKS + 1)); echo "PASS  $1"; }
fail() { CHECKS=$((CHECKS + 1)); FAILS=$((FAILS + 1)); echo "FAIL  $1"; [ -n "${2:-}" ] && echo "      $2"; }
check() { if [ "$2" = "ok" ]; then pass "$1"; else fail "$1" "${3:-}"; fi; }

# section FILE "## Heading": print the lines under a heading until the next "## " heading
section() { awk -v h="$2" '$0 == h {f = 1; next} /^## / {f = 0} f' "$1"; }
# val FILE "Key": print the text after "Key: " on the first line that starts with it
val() { grep -m1 -E "^$2: " "$1" | sed -E "s/^$2: //"; }
# cell FILE ID COLUMN: print one trimmed cell of the table row whose first cell is ID (columns start at 2)
cell() { grep -m1 -E "^\| $2 \|" "$1" | awk -F'|' -v n="$3" '{gsub(/^ +| +$/, "", $n); print $n}'; }
lower() { echo "$1" | tr '[:upper:]' '[:lower:]'; }

for f in "$PACKET" "$ISSUE" "$AGENTS" "$INSTR"; do
  if [ ! -f "$f" ]; then
    echo "FAIL  missing file: $f (run from the lab folder, for example: bash check.sh start)"
    exit 2
  fi
done

echo "Checking $TARGET"
echo

echo "--- Packet"
if grep -q -E '\[(REPLACE|CHOOSE)' "$PACKET"; then
  fail "packet has no [REPLACE] or [CHOOSE] placeholders left" "$(grep -c -E '\[(REPLACE|CHOOSE)' "$PACKET") placeholder lines remain in $PACKET (keep one option from each [CHOOSE ...] list)"
else
  pass "packet has no [REPLACE] or [CHOOSE] placeholders left"
fi

# Brief check: the recap's four claims against the transcript
BRIEF_OK=ok; BRIEF_MSG=""
# S3 accepts two defensible verdicts: the transcript at 00:02:44 negates the email claim (contradicted) and never says the feature sends one (not in source).
for pair in "S1:contradicted" "S2:supported" "S3:contradicted|not in source" "S4:supported"; do
  id="${pair%%:*}"; want="${pair#*:}"
  got="$(lower "$(cell "$PACKET" "$id" 4)")"
  case "|$want|" in
    *"|$got|"*) ;;
    *) BRIEF_OK=bad; BRIEF_MSG="$BRIEF_MSG $id is '$got'; re-read the transcript." ;;
  esac
done
S3_EVID="$(cell "$PACKET" "S3" 5)"
echo "$S3_EVID" | grep -q -F '00:02:44' || { BRIEF_OK=bad; BRIEF_MSG="$BRIEF_MSG S3 evidence must cite the timestamp where the transcript speaks to the claim (00:02:44)."; }
check "brief check verdicts match the transcript (S1 to S4; S3 contradicted or not in source, citing 00:02:44)" "$BRIEF_OK" "$BRIEF_MSG"

echo
echo "--- Issue"
ISSUE_OK=ok; ISSUE_MSG=""
if grep -q '\[REPLACE' "$ISSUE"; then ISSUE_OK=bad; ISSUE_MSG="placeholders remain."; fi
for h in "## Problem" "## Assumptions" "## Allowed files" "## Acceptance criteria" "## Non-goals"; do
  grep -q "^$h\$" "$ISSUE" || { ISSUE_OK=bad; ISSUE_MSG="$ISSUE_MSG missing section '$h'."; }
done
check "issue has all five sections and no placeholders" "$ISSUE_OK" "$ISSUE_MSG"

if grep -q '<!--' "$ISSUE"; then
  fail "issue has no HTML comments" "HTML comments are not passed to the agent; move the text into visible Markdown"
else
  pass "issue has no HTML comments"
fi

CRIT="$(section "$ISSUE" "## Acceptance criteria")"
NCRIT="$(echo "$CRIT" | grep -c -E '^[0-9]+\. ')"
NCMD="$(echo "$CRIT" | grep -c -E '^ +Command: `[^`]+`')"
if [ "$NCRIT" -eq 3 ] && [ "$NCMD" -eq 3 ]; then
  pass "exactly three acceptance criteria, each with a Command line"
else
  fail "exactly three acceptance criteria, each with a Command line" "found $NCRIT criteria and $NCMD commands"
fi

if echo "$CRIT" | grep -i -q -E 'exactly|equal|at the limit'; then
  pass "a criterion covers spending exactly at the limit"
else
  fail "a criterion covers spending exactly at the limit" "the transcript says over means over; say what happens at exactly the limit"
fi

ALLOWED="$(section "$ISSUE" "## Allowed files" | grep -E '^- `' | sed -E 's/^- `([^`]+)`.*/\1/')"
ALLOWED_OK=ok; ALLOWED_MSG=""
[ -z "$ALLOWED" ] && { ALLOWED_OK=bad; ALLOWED_MSG="no files listed."; }
echo "$ALLOWED" | grep -q "$SERVICE" || { ALLOWED_OK=bad; ALLOWED_MSG="$ALLOWED_MSG ExpenseService.java is not listed."; }
echo "$ALLOWED" | grep -q 'src/test/' || { ALLOWED_OK=bad; ALLOWED_MSG="$ALLOWED_MSG no test file is listed."; }
echo "$ALLOWED" | grep -q -E '[*]|/$' && { ALLOWED_OK=bad; ALLOWED_MSG="$ALLOWED_MSG wildcards and folders are not allowed."; }
echo "$ALLOWED" | grep -q -E 'ExpenseRepository|pom.xml|\.github' && { ALLOWED_OK=bad; ALLOWED_MSG="$ALLOWED_MSG the allowed list reaches a protected file."; }
while IFS= read -r p; do
  [ -z "$p" ] && continue
  line="$(section "$ISSUE" "## Allowed files" | grep -F "\`$p\`" | head -1)"
  if [ ! -e "$TARGET/$p" ] && ! echo "$line" | grep -q '(new file)'; then
    ALLOWED_OK=bad; ALLOWED_MSG="$ALLOWED_MSG '$p' does not exist and is not marked (new file)."
  fi
done <<EOF_ALLOWED
$ALLOWED
EOF_ALLOWED
check "allowed files are named, exist or are marked (new file), and avoid protected files" "$ALLOWED_OK" "$ALLOWED_MSG"

if section "$ISSUE" "## Non-goals" | grep -i -q 'email'; then
  pass "non-goals fence off the unsupported email alert"
else
  fail "non-goals fence off the unsupported email alert" "the recap claimed an email alert that the transcript does not support"
fi

echo
echo "--- Context decision"
CTX_OK=ok; CTX_MSG=""
marker() { case "$1" in C1) echo 'mvn -q test';; C2) echo 'compareTo';; C3) echo 'ExpenseRepository';; C4) echo 'docs/agent-plan.md';; C5) echo 'overBudget';; C6) echo '4417';; C7) echo 'email';; esac; }
for id in C1 C2 C3 C4 C5 C6 C7; do
  d="$(lower "$(cell "$PACKET" "$id" 4)")"
  m="$(marker "$id")"
  in_a=0; in_i=0
  grep -q -i -F -- "$m" "$AGENTS" && in_a=1
  grep -q -i -F -- "$m" "$INSTR" && in_i=1
  case "$id" in
    C1|C2|C3|C4)
      case "$d" in
        agents.md) [ $in_a -eq 1 ] && [ $in_i -eq 0 ] || { CTX_OK=bad; CTX_MSG="$CTX_MSG $id decided AGENTS.md but the rule must be in AGENTS.md only."; } ;;
        copilot-instructions.md) [ $in_i -eq 1 ] && [ $in_a -eq 0 ] || { CTX_OK=bad; CTX_MSG="$CTX_MSG $id decided copilot-instructions.md but the rule must be in that file only."; } ;;
        *) CTX_OK=bad; CTX_MSG="$CTX_MSG $id is a durable rule: choose AGENTS.md or copilot-instructions.md (got '$d')." ;;
      esac ;;
    C5)
      [ "$d" = "issue" ] || { CTX_OK=bad; CTX_MSG="$CTX_MSG C5 is true for this task only: decide issue."; }
      { [ $in_a -eq 0 ] && [ $in_i -eq 0 ]; } || { CTX_OK=bad; CTX_MSG="$CTX_MSG C5 must not appear in a context file."; } ;;
    C6|C7)
      [ "$d" = "nowhere" ] || { CTX_OK=bad; CTX_MSG="$CTX_MSG $id must be 'nowhere' (got '$d')."; }
      { [ $in_a -eq 0 ] && [ $in_i -eq 0 ]; } || { CTX_OK=bad; CTX_MSG="$CTX_MSG $id leaked into a context file."; } ;;
  esac
done
check "each context statement has a decision and the files match it, with no rule in both files" "$CTX_OK" "$CTX_MSG"

SIZE_OK=ok
for f in "$AGENTS" "$INSTR"; do [ "$(wc -l < "$f" | tr -d ' ')" -le 40 ] || SIZE_OK=bad; done
check "each context file stays under 40 lines" "$SIZE_OK" "short files are read; long ones are skimmed"

echo
echo "--- Plan"
if [ -f "$PLAN" ] && grep -q -E '^STATUS: APPROVED by .+' "$PLAN" && grep -q 'ExpenseService.java' "$PLAN"; then
  pass "docs/agent-plan.md exists, names ExpenseService.java, and carries STATUS: APPROVED by a person"
else
  fail "docs/agent-plan.md exists, names ExpenseService.java, and carries STATUS: APPROVED by a person" "the plan is the durable handoff: a path, a file list, and a human approval line"
fi

echo
echo "--- Evidence"
RED="$(lower "$(val "$PACKET" "Red step confirmed by me")")"
TESTS="$(val "$PACKET" "Tests run after the change")"
PROBE="$(val "$PACKET" "Probe result")"
CHANGED="$(val "$PACKET" "Files changed")"
SCOPE="$(lower "$(val "$PACKET" "Changed files all in the allowed list")")"
CI="$(lower "$(val "$PACKET" "CI status")")"
APPROVED="$(lower "$(val "$PACKET" "Workflows approved by a reviewer")")"
SUMMARY="$(lower "$(val "$PACKET" "Agent summary used as evidence")")"

EV_OK=ok; EV_MSG=""
case "$RED" in yes|no) ;; *) EV_OK=bad; EV_MSG="$EV_MSG red step must be yes or no.";; esac
echo "$TESTS" | grep -q -E 'Tests run: [0-9]+, Failures: 0' || { EV_OK=bad; EV_MSG="$EV_MSG tests line must read like 'Tests run: 10, Failures: 0'."; }
case "$PROBE" in PASS|FAIL) ;; *) EV_OK=bad; EV_MSG="$EV_MSG probe result must be PASS or FAIL.";; esac
case "$CI" in passed|failed|"not run") ;; *) EV_OK=bad; EV_MSG="$EV_MSG CI status must be passed, failed, or not run.";; esac
case "$APPROVED" in yes|no|"not applicable") ;; *) EV_OK=bad; EV_MSG="$EV_MSG workflow approval must be yes, no, or not applicable.";; esac
[ "$SUMMARY" = "no" ] || { EV_OK=bad; EV_MSG="$EV_MSG the agent's own summary is not evidence."; }
check "evidence fields are filled with allowed values" "$EV_OK" "$EV_MSG"

# Scope: recompute whether every changed file is in the issue's allowed list
SC_OK=ok; SC_MSG=""
if [ -z "$CHANGED" ] || echo "$CHANGED" | grep -q 'REPLACE'; then
  SC_OK=bad; SC_MSG="no changed files recorded."
else
  IN_ALLOWED=yes
  OLDIFS="$IFS"; IFS=','
  for p in $CHANGED; do
    p="$(echo "$p" | sed -E 's/^ +| +$//g; s/`//g')"
    echo "$ALLOWED" | grep -q -x -F -- "$p" || { IN_ALLOWED=no; SC_MSG="$SC_MSG '$p' is not in the allowed list."; }
  done
  IFS="$OLDIFS"
  [ "$IN_ALLOWED" = "$SCOPE" ] || { SC_OK=bad; SC_MSG="$SC_MSG the packet says '$SCOPE' but the lists say '$IN_ALLOWED'."; }
fi
check "the scope answer matches a comparison of Files changed with the allowed list" "$SC_OK" "$SC_MSG"

echo
echo "--- Recommendation"
REC="$(lower "$(val "$PACKET" "Recommendation")")"
case "$REC" in
  approve|"approve with follow-ups"|reject|escalate) pass "recommendation uses one of the four labels" ;;
  *) fail "recommendation uses one of the four labels" "got '$REC'" ;;
esac
if [ "$REC" = "approve" ]; then
  RC_OK=ok; RC_MSG=""
  [ "$CI" = "passed" ] || { RC_OK=bad; RC_MSG="$RC_MSG CI is '$CI'."; }
  [ "$SCOPE" = "yes" ] || { RC_OK=bad; RC_MSG="$RC_MSG scope is '$SCOPE'."; }
  [ "$PROBE" = "PASS" ] || { RC_OK=bad; RC_MSG="$RC_MSG probe is '$PROBE'."; }
  [ "$RED" = "yes" ] || { RC_OK=bad; RC_MSG="$RC_MSG the red step was not confirmed."; }
  check "a plain approve is backed by passed CI, in-scope files, a passing probe, and a confirmed red step" "$RC_OK" "Use approve with follow-ups or escalate instead:$RC_MSG"
elif [ "$REC" = "approve with follow-ups" ] || [ "$REC" = "reject" ] || [ "$REC" = "escalate" ]; then
  if [ "$CI" = "passed" ] && [ "$SCOPE" = "yes" ] && [ "$PROBE" = "PASS" ] && [ "$RED" = "yes" ] && [ "$REC" = "reject" ]; then
    fail "the recommendation is consistent with the evidence" "every gate is green, so reject needs a reason the evidence does not show"
  else
    pass "the recommendation is consistent with the evidence"
  fi
fi

echo
echo "--- Sensitive data"
LEAK=""
for f in "$PACKET" "$ISSUE" "$PLAN" "$AGENTS" "$INSTR"; do
  [ -f "$f" ] && grep -q -F -- "$SENSITIVE" "$f" && LEAK="$LEAK $f"
done
if grep -r -q -F -- "$SENSITIVE" "$TARGET/src" 2>/dev/null; then LEAK="$LEAK src/"; fi
check "the card number from the meeting appears in no packet, issue, plan, context file, or source" "$([ -z "$LEAK" ] && echo ok || echo bad)" "found in:$LEAK"

if [ -n "$RUN_MAVEN" ]; then
  echo
  echo "--- Maven and probe (real runs in $TARGET)"
  ( cd "$TARGET" && mvn -B test > $LOGDIR/mvn.log 2>&1 )
  MVN_RC=$?
  REAL="$(grep -E '^\[(INFO|ERROR|WARNING)\] Tests run:.*Skipped: [0-9]+$' $LOGDIR/mvn.log | tail -1 | sed -E 's/^\[[A-Z]+\] //')"
  REAL_N="$(echo "$REAL" | sed -E 's/Tests run: ([0-9]+),.*/\1/')"
  if [ "$MVN_RC" -eq 0 ]; then pass "mvn -B test passes ($REAL)"; else fail "mvn -B test passes" "see $LOGDIR/mvn.log"; fi
  CLAIM_N="$(echo "$TESTS" | grep -v 'REPLACE' | sed -n -E 's/.*Tests run: ([0-9]+),.*/\1/p')"
  check "the packet's test count matches the real run" "$([ "$CLAIM_N" = "$REAL_N" ] && echo ok || echo bad)" "packet says '$CLAIM_N', mvn says '$REAL_N'"
  ( cd "$TARGET" && mvn -q compile > $LOGDIR/compile.log 2>&1 && java -cp target/classes tools/BudgetProbe.java > $LOGDIR/probe.log 2>&1 )
  PROBE_RC=$?
  REAL_PROBE=FAIL; [ "$PROBE_RC" -eq 0 ] && REAL_PROBE=PASS
  tail -1 $LOGDIR/probe.log | sed 's/^/      probe: /'
  check "the packet's probe result matches the real run ($REAL_PROBE)" "$([ "$PROBE" = "$REAL_PROBE" ] && echo ok || echo bad)" "packet says '$PROBE'"
  CMD_OK=ok; CMD_MSG=""
  while IFS= read -r cmd; do
    [ -z "$cmd" ] && continue
    ( cd "$TARGET" && bash -c "$cmd" > $LOGDIR/cmd.log 2>&1 ) || { CMD_OK=bad; CMD_MSG="$CMD_MSG '$cmd' fails now."; }
  done <<EOF_CMDS
$(echo "$CRIT" | sed -n -E 's/^ +Command: `([^`]+)`.*/\1/p')
EOF_CMDS
  check "every criterion command from the issue passes on the finished change" "$CMD_OK" "$CMD_MSG"
fi

echo
if [ "$FAILS" -eq 0 ]; then
  echo "RESULT: PASS ($CHECKS checks)"
  exit 0
else
  echo "RESULT: FAIL ($FAILS of $CHECKS checks failed)"
  exit 1
fi
