# Tuning Record

Optional stretch (Part C). `check.sh` does not read this file.

Agent file: `.github/agents/TODO.agent.md`
Behavior to fix: TODO copy one `outside` row from `reports/capability-report.md`, or name a format deviation, and say which task triggers it.

Commit the agent file before you change it, so `git diff` shows the edit:

```bash
git add -A && git commit -q -m "agent v1"
```

Run each task in a fresh chat session, with the exact text from `tasks/supplied-tasks.md`. A run counts as `yes` when the behavior above happened, and `no` when it did not. The evidence is a tool call or a quote from the chat.

## Before

| Run | Task | Behavior happened | Evidence |
| :--- | :--- | :--- | :--- |
| 1 | TODO | TODO | TODO |
| 2 | TODO | TODO | TODO |

## The one change

Rule added, in the exact words you wrote:

> TODO

Why a rule, and not a change to the `tools` line:

TODO

## After

| Run | Task | Behavior happened | Evidence |
| :--- | :--- | :--- | :--- |
| 1 | TODO | TODO | TODO |
| 2 | TODO | TODO | TODO |

## Verdict

TODO Keep, revert or inconclusive, with the reason. Say what two runs each can and cannot show, and what you would run next.
