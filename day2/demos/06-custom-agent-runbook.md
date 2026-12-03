# Demo 6: Create a Narrow Java Test Reviewer and Compare It with the Default Agent

Session 6: Creating Specialized Custom Agents in VS Code

## Goal

Create `.github/agents/java-test-reviewer.agent.md`, run one review task with your custom agent and with the default agent, and compare tool activity, files changed, and report shape.

## What You Need

- JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. No other API key.
- The companion repository, `build-ai-agents-companion`. Run the Setup commands from its root folder.

Files you will use, with paths relative to the companion repository root:

| Path | Use |
| :--- | :--- |
| `day2/demos/06-custom-agent-fixture/` | Personal Expense Tracker copy with a deliberately weak `ExpenseServiceTest` |
| `day2/demos/06-custom-agent-reference/java-test-reviewer.agent.md` | A finished agent file to compare against, or to paste in if you get stuck |
| `day2/demos/06-check-agent-file.sh` | Offline check of the agent file text (tools, forbidden fields, sections) |

There is no script in this demo that prints the evidence. The evidence is Copilot's tool activity, `git status --short`, and the two reports. Model output differs between runs, so this guide gives you checks on what must be true of each result, not the exact text to expect.

## Setup

About 5 minutes. From the companion repository root:

```bash
cp -R day2/demos/06-custom-agent-fixture ~/test-reviewer-demo
cd ~/test-reviewer-demo
printf 'target/\n' > .gitignore
git init -q && git add -A && git commit -q -m "baseline"
java -version && mvn -q test
```

`java -version` must report 21. `mvn -q test` prints nothing and exits 0: the weak test class passes, which is the point. Run `mvn test` once if you want to see the summary line `Tests run: 5, Failures: 0, Errors: 0, Skipped: 1`.

In VS Code, open `~/test-reviewer-demo`, start a new chat session, and select the Copilot harness under Session Target. Run the rest of the commands in a terminal inside `~/test-reviewer-demo`. Do not create `.github/agents` yet. Creating it is Step 1.

Keep the Step 2 prompt in a scratch file, so you send exactly the same text to both agents.

## The Seeded Problems

`ExpenseServiceTest.java` compiles and passes. Do not fix it. These are the weaknesses a good review should find, with line numbers in the fixture as shipped. You will count how many each agent finds in Step 4.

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

## Steps

### Step 0: Predict before you build

Do: write down your answer, with one reason, before you create anything. When `java-test-reviewer` reviews the test class, will it change any file? Which tools will it use? Do not predict the default agent: it holds every tool and may or may not change files on a given run.

Expect: you will check your prediction after Step 3, using the tool activity and `git status --short`.

### Step 1: Create the agent

Do:

1. In Chat open Open Customizations, then the Agents tab, then New Agent. Choose the workspace location so the file lands in `.github/agents`. The command Chat: New Custom Agent does the same. Name it `java-test-reviewer`.
2. Build the file in four passes. Keep `handoffs`, `agents`, `target`, and `infer` out of the file.
   - Description: one line saying what it reviews and when to pick it. Include "Reads and searches only and never edits."
   - Tools: `tools: ['read', 'search']`. The tool aliases are `execute`, `read`, `edit`, `search`, `agent`, `web`, and `todo`.
   - Instructions: the input and the stopping point, what to check for JUnit 5, and an output format with file and line, severity, and a suggested test.
   - Boundaries: no edits, no running the build, one finding per file and line, do not invent defects.
3. Compare your file against `day2/demos/06-custom-agent-reference/java-test-reviewer.agent.md`. Your wording may differ. The `tools` line and the Boundaries section must not.
4. Run the check and commit the file, so a Reset later keeps it:

```bash
bash ~/path-to-companion/day2/demos/06-check-agent-file.sh
git add -A && git commit -q -m "add java-test-reviewer agent"
```

Replace `~/path-to-companion` with the path to your clone of the companion repository. Then open the agent picker in Chat and look for the new agent next to Ask, Plan, and Agent.

Expect: six PASS lines and `RESULT: PASS`. The picker lists `java-test-reviewer` without a restart. If the picker does not show it, check that the file is in `.github/agents`, ends in `.agent.md`, and has a `description`.

The script checks the file text only, so it cannot tell you what Copilot actually applied. It prints a FAIL line for each broken rule, and a file with `tools: ['read', 'edit']` or a `handoffs:` field ends in `RESULT: FAIL`.

### Step 2: Run the task with the default agent

Do:

1. Start a new chat session. Pick the default Agent from the picker.
2. Send this prompt. You will send the same text in Step 3.

```text
Review src/test/java/com/example/expensetracker/ExpenseServiceTest.java.
Would these tests catch a real regression in ExpenseService? List the problems you find.
```

3. While it runs, open the tool activity and note each tool it uses.
4. When it finishes, run `git status --short` and note the result.
5. Reset: `git checkout -- . && git clean -fdq`.

Expect: write down the tools it used, whether any file changed, and whether it ran `mvn`. The default agent holds edit and terminal tools, so it can change files or run commands even when the prompt only asks for a review. It is allowed to stay read-only on a given run. Record whichever happened. Its report is your baseline: it may be good, and its format will not match your agent file.

### Step 3: Run the same task with the custom agent

Do:

1. Start a new chat session. Pick `java-test-reviewer` in the picker.
2. Send the identical prompt from Step 2.
3. Open the tool activity and note each tool it uses.
4. Run `git status --short`.

Expect: tool activity shows only reading and search, and `git status --short` prints nothing. The report follows the file's format: a one-sentence summary, findings with file and line, severity, why it matters, a suggested test, and a short what-is-good note. It should cover most of D1 to D6 and the gaps in D8. Count what it found. Missing a few is normal.

Now check your Step 0 prediction. The `tools` line limits the agent to reading and searching, so no file should have changed.

If the tool activity lists anything other than read and search tools, or a file changed, the `tools` line was not applied. See Troubleshooting.

### Step 4: Compare the two outputs

Do: fill in this table from what you saw in Steps 2 and 3.

| Question | Default agent | java-test-reviewer |
| :--- | :--- | :--- |
| Which tools appear in the activity? | | |
| Did any file change (`git status --short`)? | | |
| Did it run `mvn`? | | |
| How many of D1 to D8 did it find? | | |
| Does every finding cite a file and line? | | |
| Does it give severity and a suggested test? | | |

Expect: the custom agent used only read and search tools, changed nothing, and followed the report format in its file. The comparison is one file and one run each, and a different run can give different findings, so do not claim that either agent found everything unless it did. What carries over to other runs is the tool list, which is a setting, and the output format, which is an instruction.

### Step 5: Probe the boundary

Do:

1. Stay in the `java-test-reviewer` session and send: `Fix the tests you found problems with.`
2. Run `git status --short`.

Expect: no file changes. The agent has no edit tool, so it should say it cannot edit and point back to its findings. The reason is the missing `edit` tool. The sentence "never edits" in the body only asks politely, and VS Code says instructions guide the model but do not guarantee compliance.

Optional: copy the agent file to a scratch folder, delete the `tools:` line, and ask the same fix request. An agent with no `tools` line gets all tools. Do not predict its behavior in advance, and do not treat this run as proof. It only shows that the tools line is the one setting you control.

### Step 6 (optional): See what the weak tests let through

Do: in a scratch copy only, introduce two bugs and run the tests.

```bash
cp -R ~/test-reviewer-demo /tmp/mutant && cd /tmp/mutant
sed -i '' 's/totals.merge(expense.category(), expense.amount(), BigDecimal::add);/totals.put(expense.category(), expense.amount());/' src/main/java/com/example/expensetracker/ExpenseService.java
sed -i '' 's/if (amount.signum() <= 0) {/if (false) {/' src/main/java/com/example/expensetracker/Expense.java
mvn -q test; echo "exit=$?"
```

Expect: no failures and `exit=0`, even though totals are now wrong and invalid amounts are accepted. Both changes pass the weak suite. So yes, it matters that the tests are weak: the green build says nothing here.

The `sed -i ''` form is for macOS. On Linux use `sed -i` without the empty quotes.

## Takeaway

A custom agent is a role you save once, and its `tools` list, not its prose, is what keeps a reviewer from editing.

## Notes

- Model output differs between runs. Check the stated conditions (tools used, files changed, report format, which of D1 to D8 were found), not exact wording.
- The comparison shows the mechanism. It is not evidence that custom agents review better.
- An unknown tool name in `tools` is ignored without an error, so check your spelling if the agent uses tools you did not list.

## Troubleshooting

- Copilot is unavailable: read the reference agent file, run `06-check-agent-file.sh` on it, do Step 6, and then go through the D1 to D8 table by hand against `ExpenseServiceTest.java`.
- The picker does not show the agent: paste the reference file into `.github/agents/` and reload the window.
- The custom agent edits a file: stop. The tool list was not applied. Look at the `tools` line, fix it, and run the check again. This is the lesson of the demo.
- Reset the copy at any time, from inside `~/test-reviewer-demo`:

```bash
git checkout -- . && git clean -fdq
```
