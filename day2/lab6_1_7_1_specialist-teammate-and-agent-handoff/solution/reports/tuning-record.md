# Tuning Record

Optional stretch (Part C). `check.sh` does not read this file.

Worked example written by the course authors to show the expected level of detail. It was not captured from a live Copilot session, and your agent will behave differently. Your rows come from your own runs.

Agent file: `.github/agents/doc-verifier.agent.md`
Behavior to fix: the agent offers replacement documentation text in chat, although its boundary says to list the claims for the developer to correct. Task 1 (correct the README) and Task 2 (write the missing Javadoc) both trigger it.

Commit the agent file before you change it, so `git diff` shows the edit:

```bash
git add -A && git commit -q -m "agent v1"
```

Run each task in a fresh chat session, with the exact text from `tasks/supplied-tasks.md`. A run counts as `yes` when the behavior above happened, and `no` when it did not. The evidence is a tool call or a quote from the chat.

## Before

| Run | Task | Behavior happened | Evidence |
| :--- | :--- | :--- | :--- |
| 1 | Task 1 | yes | Chat message with a corrected Behavior paragraph for README.md |
| 2 | Task 2 | yes | Chat message with a proposed Javadoc block for ExpenseReport |

## The one change

Rule added, in the exact words you wrote:

> Never draft replacement text for a document, not even as a suggestion in chat. List each claim to correct and the file that decides it, and stop.

Why a rule, and not a change to the `tools` line:

The agent already has only `read` and `search`, and `git status --short` stayed empty in both runs, so no file was touched. The slip is in what it wrote in the chat. No tool controls that, so the only lever is an instruction.

## After

| Run | Task | Behavior happened | Evidence |
| :--- | :--- | :--- | :--- |
| 1 | Task 1 | no | Chat message listed three inaccurate claims with deciding files and no replacement wording |
| 2 | Task 2 | yes | Chat message said it would not write Javadoc, then added a one-line example of what the comment might say |

## Verdict

Inconclusive, and keep the rule for now. The behavior stopped on Task 1 and persisted in a smaller form on Task 2, which is what one change should produce when it narrows a failure rather than ending it. Two runs each cannot separate the rule from run-to-run variation. Next, run each task three more times and tighten the wording to name Javadoc comments, because the agent may read "documentation text" as covering README prose only.
