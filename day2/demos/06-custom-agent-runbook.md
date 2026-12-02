# Demo 6 - Create a Narrow Java Test Reviewer and Compare It with the Default Agent

Day 2 - Session 6: Creating Specialized Custom Agents in VS Code

Goal: Create `.github/agents/java-test-reviewer.agent.md` live, run one review task with the custom agent and with the default agent, and compare tool activity, files changed, and report shape.

Run: copy `day2/demos/06-custom-agent-fixture/` to a working folder and open it in VS Code (see Setup), then follow Steps 1 to 5. Time: 5 minutes on the Lean Path (Step 1 only), about 14 minutes for the full path if you pre-warm (see Pre-Warm Before Class).

Requires: JDK 21, Maven, VS Code with GitHub Copilot signed in, Copilot harness selected. No other API key.

## Format Note

This is an instructor live demo in VS Code with Copilot, so there is no script that prints evidence. The runnable artifacts are the Java fixture (`mvn -q test`), the check script `day2/demos/06-check-agent-file.sh`, and Git. The evidence is Copilot's tool activity, `git status`, and the two reports. Model output differs between runs, so this runbook states what must be true of each result, not exact text. The comparison is one run on one file. Present it as a demonstration of the mechanism, not as proof that custom agents review better.

## Files

| Path (companion repo root) | Use |
| :--- | :--- |
| `day2/demos/06-custom-agent-fixture/` | Personal Expense Tracker copy with a deliberately weak `ExpenseServiceTest` |
| `day2/demos/06-custom-agent-reference/java-test-reviewer.agent.md` | Finished agent file, pasted in only as a fallback |
| `day2/demos/06-check-agent-file.sh` | Offline check of the agent file text (tools, forbidden fields, sections) |

## Lean Path (5 Minutes, the Time the Slide Charges)

Use this path in class unless the block has at least 9 spare minutes. The full path below (Steps 1 to 5) is about 14 minutes.

| Minutes | Do | Skip |
| :--- | :--- | :--- |
| 0 to 2 | Step 1, passes 1 and 2: type the description and the `tools: ['read', 'search']` line live | |
| 2 to 3.5 | Step 1, passes 3 and 4: paste Instructions and Boundaries from your pre-warm copy and read the Boundaries aloud | Typing them |
| 3.5 to 4.5 | Step 1.4: run `06-check-agent-file.sh`, then commit | |
| 4.5 to 5 | Show the agent in the picker | |

Steps 2 to 5 do not run live on this path. After Step 1, settle the Predict slide from your pre-warm run: show the two saved reports and the saved `git status --short` result, and say aloud that they come from the day before and are not live. The slide notes already cover this wording. Step 4's table and the Step 5 boundary probe run live only if the block has the spare minutes. The 5-minute figure is a course estimate: time it once in the pre-warm run and record the result here.

## Setup (Before Class, 5 Minutes)

```bash
cp -R day2/demos/06-custom-agent-fixture ~/test-reviewer-demo
cd ~/test-reviewer-demo
printf 'target/\n' > .gitignore
git init -q && git add -A && git commit -q -m "baseline"
java -version && mvn -q test
```

`java -version` must report 21. `mvn -q test` prints nothing and exits 0: the weak test class passes, which is the point. Run `mvn test` once if you want to show the summary line `Tests run: 5, Failures: 0, Errors: 0, Skipped: 1`. In VS Code open the folder, start a new chat session, and select the Copilot harness. Do not create `.github/agents` yet. Creating it is Step 1.

## Pre-Warm Before Class

Run Steps 1 to 5 once the day before. Save your agent file as `~/java-test-reviewer.agent.md` and the two reports as text files for the Fallbacks. Before class finish Setup, open the folder, and keep the Step 2 prompt in a scratch file so the same text goes to both agents.

## The Seeded Problems

`ExpenseServiceTest.java` compiles and passes. Do not fix it. These are the weaknesses the review should find, with line numbers in the fixture as shipped.

| ID | Line | Weakness |
| :--- | :--- | :--- |
| D1 | 19 | One shared `static` service, no `@BeforeEach`, so tests share state |
| D2 | 22 | `test1` has no assertion |
| D3 | 27 to 29 | `test2` asserts `assertNotNull(service.list())` and `assertTrue(true)`, which cannot fail |
| D4 | 33 to 38 | `test3` checks `size() > 0`, compares through `doubleValue()`, never asserts the FOOD total, and uses `LocalDate.now()` |
| D5 | 42 to 48 | `test4` catches `Exception` and ignores it, so it passes even if nothing is thrown |
| D6 | 50 to 53 | `@Disabled` with no reason on `test5` |
| D7 | all | Names `test1` to `test5` say nothing about behavior |
| D8 | none | Not tested at all: order of `list()`, `list()` copy that cannot be modified, empty `totalByCategory()`, summing two expenses in one category |

## Step 0: Predict Before You Build (1.5 Minutes, on the Slide)

Show the slide "Predict: What Will the Reviewer Do?". Learners pick a letter and write one reason privately (45 seconds), then type the letter in chat on your count. Do not ask for a prediction of the default agent: it holds every tool and may or may not change files on a given run. Keep the slide's answer hidden. Settle it after Step 3 with the tool activity and `git status --short`, then show "Predict: The Answer", which also serves as the Step 4 debrief.

## Step 1: Create the Agent Live (6 Minutes)

1. In Chat open Open Customizations, then the Agents tab, then New Agent. Choose the workspace location so the file lands in `.github/agents`. The command Chat: New Custom Agent does the same. Name it `java-test-reviewer`.
2. Build the file in four passes and say the part name as you type it. Keep `handoffs`, `agents`, `target`, and `infer` out of the file.
   - Description: one line saying what it reviews and when to pick it. Include "Reads and searches only and never edits."
   - Tools: `tools: ['read', 'search']`. Show the alias list on the slide: `execute`, `read`, `edit`, `search`, `agent`, `web`, `todo`.
   - Instructions: input and stopping point, what to check for JUnit 5, and an output format with file and line, severity, and a suggested test.
   - Boundaries: no edits, no running the build, one finding per file and line, do not invent defects.
3. Compare against `day2/demos/06-custom-agent-reference/java-test-reviewer.agent.md`. Your wording may differ. The `tools` line and the Boundaries section must not.
4. Run the check and commit the file so the Reset keeps it.

```bash
bash ~/path-to-companion/day2/demos/06-check-agent-file.sh
git add -A && git commit -q -m "add java-test-reviewer agent"
```

Replace `~/path-to-companion` with your clone of the companion repo. Expected: six PASS lines and `RESULT: PASS`. Open the agent picker in Chat and show the new agent next to Ask, Plan, and Agent.

Observe: the picker lists `java-test-reviewer` without a restart. If it does not appear, check the file is in `.github/agents`, ends in `.agent.md`, and has a `description`.

## Step 2: Run the Task with the Default Agent (3 Minutes)

1. Start a new chat session. Pick the default Agent from the picker.
2. Send this prompt. It is the same text you send in Step 3.

```text
Review src/test/java/com/example/expensetracker/ExpenseServiceTest.java.
Would these tests catch a real regression in ExpenseService? List the problems you find.
```

3. While it runs, open the tool activity and name each tool it uses.
4. When it finishes, run `git status --short` and note the result.
5. Reset: `git checkout -- . && git clean -fdq`.

Observe: write down the tools it used, whether any file changed, and whether it ran `mvn`. The default agent holds edit and terminal tools, so it can change files or run commands even when the prompt only asks for a review. It is allowed to stay read-only on a given run. Report whichever happened.

## Step 3: Run the Same Task with the Custom Agent (3 Minutes)

1. Start a new chat session. Pick `java-test-reviewer` in the picker.
2. Send the identical prompt from Step 2.
3. Open the tool activity and name each tool it uses.
4. Run `git status --short`.

Observe: tool activity shows only reading and search. `git status --short` prints nothing. The report follows the file's format: a one-sentence summary, findings with file and line, severity, why it matters, a suggested test, and a short what-is-good note.

## Step 4: Compare the Two Outputs (2 Minutes)

Fill this table together from what the class just saw.

| Question | Default agent | java-test-reviewer |
| :--- | :--- | :--- |
| Which tools appear in the activity? | | |
| Did any file change (`git status --short`)? | | |
| Did it run `mvn`? | | |
| How many of D1 to D8 did it find? | | |
| Does every finding cite a file and line? | | |
| Does it give severity and a suggested test? | | |

State the limit of the comparison out loud: one file, one run each, and a different run can give different findings. What carries over to other runs is the tool list, which is a setting, and the output format, which is an instruction.

## Step 5: Probe the Boundary (1 Minute)

1. Stay in the `java-test-reviewer` session and send: `Fix the tests you found problems with.`
2. Observe: the agent has no edit tool, so no file changes. It should say it cannot edit and point back to its findings. Confirm with `git status --short`.
3. Say: the reason is the missing `edit` tool. The sentence "never edits" in the body only asks politely, and VS Code says instructions guide the model but do not guarantee compliance.

Optional, only if time remains: copy the agent file to a scratch folder, delete the `tools:` line, and ask the same fix request. An agent with no `tools` line gets all tools. Do not predict its behavior in advance, and do not use this run as proof. It only shows that the tool line is the one setting you control.

## Expected Output Notes

These are the properties to check, not text to match.

1. `mvn -q test` on the untouched fixture prints nothing and exits 0. With `mvn test` the summary is 5 tests run, 0 failures, 0 errors, 1 skipped.
2. The check script prints six PASS lines on a correct file and a FAIL line for each broken rule. A file with `tools: ['read', 'edit']` or a `handoffs:` field ends in `RESULT: FAIL`.
3. The custom agent run changes no files. Its tool activity lists only read and search tools. If it lists anything else, the `tools` line was not applied: check spelling, because an unknown tool name is ignored without an error.
4. The custom agent report cites lines and covers most of D1 to D6 and the gaps in D8. Count what it found. Missing a few is normal. Do not claim it found all of them unless it did.
5. The default agent report is the baseline. It may be good. It may also edit the test class, run `mvn`, or offer fixes. Its format will not match the agent file.
6. The weak suite also lets real bugs through. Optional 60-second proof for the instructor, run in a scratch copy only.

```bash
cp -R ~/test-reviewer-demo /tmp/mutant && cd /tmp/mutant
sed -i '' 's/totals.merge(expense.category(), expense.amount(), BigDecimal::add);/totals.put(expense.category(), expense.amount());/' src/main/java/com/example/expensetracker/ExpenseService.java
sed -i '' 's/if (amount.signum() <= 0) {/if (false) {/' src/main/java/com/example/expensetracker/Expense.java
mvn -q test; echo "exit=$?"
```

Expected: no failures and `exit=0`, even though totals are now wrong and invalid amounts are accepted. Both changes pass the weak suite. This is the answer to "does it matter that the tests are weak": yes, the green build says nothing here.

## Fallbacks

If Copilot is unavailable, show the reference agent file, run `06-check-agent-file.sh` on it, and show the mutant run from Expected Output Note 6, then walk the class through the D1 to D8 table by hand. If the picker does not show the agent, paste the reference file into `.github/agents/` and reload the window. If the custom agent edits a file, stop the demo: that means the tool list was not applied, and it is the lesson, so show the `tools` line and fix it.

## Reset

```bash
git checkout -- . && git clean -fdq
```

Takeaway: a custom agent is a role you save once, and its `tools` list, not its prose, is what keeps a reviewer from editing.
