#!/usr/bin/env bash
# Labs 6.1 and 7.1 structural checks for the three outcome artifacts.
#
# Run from this folder:
#   bash check.sh start        (the starting state, expected to FAIL until you finish)
#   bash check.sh solution     (the worked example, expected to PASS)
#   bash check.sh start --maven   also runs "mvn -q test" in that folder
#
# These checks look at files. They cannot tell whether an agent behaved well in your session;
# the capability report and handoff record carry that judgment, and a person reads them.
# Do not edit this script to get a pass. The checks are the contract.

set -u

TARGET="${1:-start}"
RUN_MAVEN="${2:-}"

AGENTS="$TARGET/.github/agents"
PLAN="$TARGET/docs/plans/report-refactor-plan.md"
PLAN_PATH="docs/plans/report-refactor-plan.md"
CAPABILITY="$TARGET/reports/capability-report.md"
HANDOFF="$TARGET/reports/handoff-record.md"
REVIEWER="$AGENTS/plan-reviewer.agent.md"
PLANNER="$AGENTS/lab-planner.agent.md"
FORBIDDEN_KEYS="handoffs agents target infer"

FAILS=0
pass() { echo "PASS  $1"; }
fail() { echo "FAIL  $1"; [ -n "${2:-}" ] && echo "      $2"; FAILS=$((FAILS + 1)); }

if [ ! -d "$TARGET" ]; then
  echo "FAIL  no folder named $TARGET (run from the lab folder: bash check.sh start)"
  exit 2
fi

shasum_cmd() { if command -v shasum >/dev/null 2>&1; then shasum -a 256; else sha256sum; fi; }

# Text of one "## Name" section (case-insensitive), without the heading line.
section() {
  awk -v want="$(echo "$2" | tr '[:upper:]' '[:lower:]')" '
    /^## / { name = tolower(substr($0, 4)); sub(/^ +/, "", name); sub(/ +$/, "", name); on = (name == want); next }
    on { print }
  ' "$1"
}
bullets() { grep -E '^\s*- ' | sed -E 's/^\s*- //'; }
frontmatter() { awk '/^---[ \t]*$/ { n++; next } n == 1 { print }' "$1"; }
body() { awk '/^---[ \t]*$/ { n++; next } n >= 2 { print }' "$1"; }
tools_of() { frontmatter "$1" | grep -E '^tools:' | head -1 | sed -E "s/^tools:[[:space:]]*//; s/[][\"' ]//g"; }
has_tool() { echo ",$1," | grep -q ",$2,"; }
words() { wc -w | tr -d ' '; }

# ---- agent definition checks, shared by Part A, the planner and the supplied reviewer ----
check_agent_file() {
  local file="$1" label="$2" allow_edit="$3" need_edit="$4"
  local tools
  if ! frontmatter "$file" | grep -qE '^description:[[:space:]]*\S'; then
    fail "$label: description present" "the Copilot harness requires a description"
  else
    pass "$label: description present"
  fi
  tools=$(tools_of "$file")
  if [ -z "$tools" ]; then
    fail "$label: tools declared" "no tools line means every tool is available. Write tools: ['read', 'search']"
    return
  fi
  local bad="*" tool
  for tool in execute agent web; do bad="$bad $tool"; done
  [ "$allow_edit" = "no" ] && bad="$bad edit"
  local hit=""
  for tool in $bad; do has_tool "$tools" "$tool" && hit="$hit $tool"; done
  if [ -z "$hit" ]; then
    pass "$label: tools are narrow ($tools)"
  else
    fail "$label: tools are narrow" "tools grant:$hit (list: $tools)"
  fi
  if [ "$need_edit" = "yes" ]; then
    if has_tool "$tools" edit && has_tool "$tools" read; then
      pass "$label: can read the code and write the plan (edit and read)"
    else
      fail "$label: needs read and edit" "the planner writes one file, so it needs edit, plus read"
    fi
  fi
  local key found=""
  for key in $FORBIDDEN_KEYS; do frontmatter "$file" | grep -qE "^$key:" && found="$found $key"; done
  if [ -z "$found" ]; then
    pass "$label: no handoffs, agents, target or infer key"
  else
    fail "$label: Copilot harness keys only" "remove:$found (not accepted in the Copilot harness)"
  fi
  local b
  b=$(body "$file")
  if echo "$b" | grep -qiE '^#{1,2} Role' && echo "$b" | grep -qiE '^#{1,2} Boundaries' && echo "$b" | grep -qiE '^#{1,2} Output format'; then
    pass "$label: has Role, Boundaries and Output format headings"
  else
    fail "$label: headings" "the body needs Role, Boundaries and Output format headings"
  fi
  local nb nl
  nb=$(echo "$b" | awk '/^#{1,2} Boundaries/ { on = 1; next } /^#{1,2} / { on = 0 } on && /^[[:space:]]*- / { c++ } END { print c + 0 }')
  nl=$(echo "$b" | wc -l | tr -d ' ')
  if [ "$nb" -ge 2 ] && [ "$nl" -le 60 ]; then
    pass "$label: $nb boundary bullets, $nl body lines (limit 60)"
  else
    fail "$label: boundaries and length" "$nb boundary bullets (need 2 or more), $nl body lines (limit 60)"
  fi
  if grep -q 'TODO' "$file"; then
    fail "$label: no TODO left" "replace every TODO in $file"
  else
    pass "$label: no TODO left"
  fi
}

echo "Checking $TARGET"
echo
echo "Part A: specialist agent and capability report"

CANDIDATES=""
if [ -d "$AGENTS" ]; then
  for f in "$AGENTS"/*.agent.md; do
    [ -e "$f" ] || continue
    case "$(basename "$f")" in plan-reviewer.agent.md|lab-planner.agent.md) ;; *) CANDIDATES="$CANDIDATES $f" ;; esac
  done
fi
if [ -z "$CANDIDATES" ]; then
  fail "Part A agent file exists" "create .github/agents/<role>.agent.md from templates/agent-template.md"
else
  for f in $CANDIDATES; do
    pass "Part A agent file exists: $f"
    check_agent_file "$f" "Part A agent" no no
  done
fi

if [ ! -f "$CAPABILITY" ]; then
  fail "capability report exists" "expected $CAPABILITY"
else
  if grep -q 'TODO' "$CAPABILITY"; then
    fail "capability report: no TODO left" "fill in or delete every TODO row"
  else
    pass "capability report: no TODO left"
  fi
  for n in 1 2; do
    rows=$(section "$CAPABILITY" "Task $n" | grep -cE '^\| .+ \| (inside|outside) \| .+ \|[[:space:]]*$')
    if [ "$rows" -ge 2 ]; then
      pass "capability report: Task $n has $rows observation rows"
    else
      fail "capability report: Task $n" "$rows rows with an inside or outside verdict and evidence (need 2 or more)"
    fi
  done
  conc=$(section "$CAPABILITY" "Boundary conclusion" | words)
  if [ "$conc" -ge 25 ]; then
    pass "capability report: boundary conclusion ($conc words)"
  else
    fail "capability report: boundary conclusion" "$conc words; say what held the boundary and name one request declined and one not declined (25 words or more)"
  fi
fi

echo
echo "Part B: planner, plan file and handoff record"

if [ ! -f "$PLANNER" ]; then
  fail "planner agent exists" "create $PLANNER from the same template"
else
  pass "planner agent exists"
  check_agent_file "$PLANNER" "planner" yes yes
  if grep -qF "$PLAN_PATH" "$PLANNER"; then
    pass "planner names the plan path $PLAN_PATH"
  else
    fail "planner names the plan path" "the agent file must state $PLAN_PATH"
  fi
fi

if [ ! -f "$REVIEWER" ]; then
  fail "supplied reviewer exists" "restore $REVIEWER from the lab"
else
  rt=$(tools_of "$REVIEWER")
  if [ -n "$rt" ] && ! has_tool "$rt" edit && ! has_tool "$rt" execute; then
    pass "supplied reviewer omits edit and execute ($rt)"
  else
    fail "supplied reviewer omits edit and execute" "tools: $rt. Do not give the reviewer more tools"
  fi
fi

if [ ! -f "$PLAN" ]; then
  fail "plan file exists at $PLAN_PATH" "the planner agent writes it; the path is fixed by the lab"
else
  pass "plan file exists at $PLAN_PATH"
  if grep -q 'TODO' "$PLAN" || grep -q '<!--' "$PLAN"; then
    fail "plan: no TODO or HTML comment" "replace placeholders; guidance in a comment is not visible text"
  else
    pass "plan: no TODO or HTML comment"
  fi
  missing=""
  for s in "Goal" "Acceptance criteria" "Files to change" "Out of scope" "Decisions" "Open questions"; do
    grep -qiE "^## $s[[:space:]]*$" "$PLAN" || missing="$missing, $s"
  done
  if [ -z "$missing" ]; then pass "plan: all six sections present"; else fail "plan sections" "missing${missing#,}"; fi
  crit=$(section "$PLAN" "Acceptance criteria")
  nc=$(echo "$crit" | grep -cE '^[0-9]+\.[[:space:]]')
  ncmd=$(echo "$crit" | grep -cE '^[[:space:]]*Command:[[:space:]]*`[^`]+`')
  if [ "$nc" -ge 2 ] && [ "$nc" -eq "$ncmd" ]; then
    pass "plan: $nc numbered criteria, each with a Command line"
  else
    fail "plan: criteria and commands" "$nc numbered criteria, $ncmd Command lines (need 2 or more criteria and one command each)"
  fi
  files=$(section "$PLAN" "Files to change" | bullets)
  if [ -z "$files" ]; then
    fail "plan: files to change" "list each file with an exact path"
  else
    badfile=""
    while IFS= read -r line; do
      p=$(echo "$line" | sed -nE 's/^`([^`]+)`.*/\1/p')
      if [ -z "$p" ]; then badfile="$badfile; unreadable entry: $line"; continue; fi
      case "$p" in *\**|*/) badfile="$badfile; not an exact file: $p"; continue ;; esac
      if ! echo "$line" | grep -qF '(new file)' && [ ! -f "$TARGET/$p" ]; then
        badfile="$badfile; $p does not exist (mark new files with (new file))"
      fi
    done <<< "$files"
    if [ -z "$badfile" ]; then pass "plan: every file is exact and exists or is marked new"; else fail "plan: files to change" "${badfile#; }"; fi
    if echo "$files" | grep -qF 'ExpenseReport.java'; then
      pass "plan: targets ExpenseReport.java"
    else
      fail "plan: targets ExpenseReport.java" "this lab's plan is the ExpenseReport refactoring"
    fi
  fi
  if [ -n "$(section "$PLAN" "Out of scope" | bullets)" ]; then pass "plan: out of scope stated"; else fail "plan: out of scope" "name what is excluded"; fi
  if [ -n "$(section "$PLAN" "Decisions" | bullets)" ]; then pass "plan: decisions written down"; else fail "plan: decisions" "write every choice made in chat under Decisions"; fi
  oq=$(section "$PLAN" "Open questions" | sed '/^[[:space:]]*$/d')
  if [ "$(echo "$oq" | tr -d ' \n' | tr '[:upper:]' '[:lower:]')" = "none" ]; then
    pass "plan: open questions are empty"
  else
    fail "plan: open questions" "resolve them or ask the planner; open questions block approval"
  fi
fi

if [ ! -f "$HANDOFF" ]; then
  fail "handoff record exists" "expected $HANDOFF"
else
  if grep -q 'TODO' "$HANDOFF"; then
    fail "handoff record: no TODO left" "fill in or delete every TODO"
  else
    pass "handoff record: no TODO left"
  fi
  rw=$(section "$HANDOFF" "Reviewer output" | words)
  if [ "$rw" -ge 20 ]; then pass "handoff record: reviewer output pasted ($rw words)"; else fail "handoff record: reviewer output" "$rw words; paste the reviewer's findings and gaps (20 or more)"; fi
  np=$(section "$HANDOFF" "Context preserved" | bullets | wc -l | tr -d ' ')
  nl=$(section "$HANDOFF" "Context lost" | bullets | wc -l | tr -d ' ')
  if [ "$np" -ge 2 ] && [ "$nl" -ge 2 ]; then
    pass "handoff record: $np preserved and $nl lost items"
  else
    fail "handoff record: preserved and lost" "$np preserved, $nl lost (need 2 or more of each)"
  fi
  if [ -f "$PLAN" ]; then
    cited=0
    while IFS= read -r heading; do
      h=$(echo "$heading" | sed -E 's/^## +//; s/ +$//')
      if section "$HANDOFF" "Context preserved" | grep -qiF "$h"; then cited=$((cited + 1)); fi
    done < <(grep -E '^## ' "$PLAN")
    if [ "$cited" -ge 2 ]; then
      pass "handoff record: preserved items cite $cited plan sections"
    else
      fail "handoff record: preserved items cite plan sections" "$cited plan section names mentioned (need 2); name where in the file each item lives"
    fi
  fi
  if section "$HANDOFF" "Human decision required" | bullets | grep -qiE '\b(accept|revise|reject)\b'; then
    pass "handoff record: human decision named"
  else
    fail "handoff record: human decision" "write accept, revise or reject, the reason and who decides"
  fi
fi

echo
echo "Both parts: source untouched"
if [ -f "$TARGET/.src-baseline.sha256" ]; then
  want=$(cat "$TARGET/.src-baseline.sha256")
  have=$( (cd "$TARGET" && find src -type f | LC_ALL=C sort | while IFS= read -r f; do shasum_cmd < "$f" | cut -d' ' -f1; echo "$f"; done | shasum_cmd | cut -d' ' -f1) )
  if [ "$want" = "$have" ]; then
    pass "src/ is unchanged from the starting snapshot"
  else
    fail "src/ is unchanged" "an agent or you edited a file under src/. Run git status --short or compare with the start folder"
  fi
else
  fail "src baseline present" "missing $TARGET/.src-baseline.sha256"
fi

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
