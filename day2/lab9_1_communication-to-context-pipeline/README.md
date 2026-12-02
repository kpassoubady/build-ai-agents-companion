# Lab 9.1: Communication-to-Context Pipeline

Turn a supplied incident email thread into a verified development brief and a context-placement table, checking every claim of a summary against the source.

Time: 30 minutes, of which the first 2.5 are the instructor briefing on the lab slide, so the clock below runs 27.5 minutes. Format: pairs, one driver and one navigator, swapping at the midpoint.

---

## Scenario

A customer reported that the Personal Expense Tracker's month-end report shows 0.00 for expenses dated on the last day of the month. Six people discussed it in an email thread. You have to hand the next developer, or an agent, a brief they can trust. A summary of the thread is where mistakes enter: it can name the wrong owner, turn an open question into a decision, or repeat a customer's phone number. Nothing from the summary goes into an issue or a repository until a person has found it in the thread.

All people, customers, hosts and keys in this lab are fictional. The "key" is a placeholder string, not a credential.

## Objectives

By the end of the lab you can:

- Produce or obtain a summary that lists decisions, owners and open questions.
- Split the summary into single claims and trace each to a quoted line of the source.
- Write a brief in which every statement carries a line reference and a checked claim.
- Sort each detail into an issue, a repository artifact, or nowhere.

## Two Paths

| Path | You need | Summary comes from |
| :--- | :--- | :--- |
| **Copilot path** | A work or school Microsoft Copilot account | You paste or upload `start/source/incident-thread.txt` into Copilot Chat, or run Copilot on an open thread, and ask for decisions, owners and open questions |
| **Fallback path** | Nothing but a text editor and JDK 21 | `start/source/draft-summary.md`, a prepared summary with errors planted on purpose |

Both paths use the same claim check, brief, placement table and `check.sh`. Choose the fallback path if you have no licence, if the feature is missing in your account, or if time is short. It is a complete route, not a lesser one: the skill under test is checking, not prompting. Use a work account only, and never paste real incident content into any tool. The licence you need depends on your tenant, so read the label shown in the product and ask your administrator when unsure.

Suggested prompt for the Copilot path:

```text
Summarize this incident thread. List the decisions, who owns each, and the open questions.
Use only what is written in the thread. Mark anything you are unsure of.
```

## Folder Map

| Path | Purpose |
| :--- | :--- |
| `start/source/incident-thread.txt` | The only source of truth. Line numbers are physical lines |
| `start/source/draft-summary.md` | Fallback summary to check |
| `start/claim-check.md` | Your claim table. One worked example row |
| `start/brief.md` | Your brief template |
| `start/placement.md` | Your placement table. One worked example row |
| `start/repo/AGENTS.md` | The repository's current context file, where a stable convention could go |
| `sensitive-terms.txt` and `CheckPipeline.java` | Used by `check.sh`. Do not edit |
| `check.sh` | The structure and traceability check |
| `solution/` | The answer key and a filled snapshot. Open it only after your own attempt |

## Setup

You need JDK 21 for the check. No Maven, network or licence is needed. From the repository root:

```bash
cd day2/lab9_1_communication-to-context-pipeline
nl -ba start/source/incident-thread.txt
bash check.sh start
```

The check fails on `start/` because the templates are unfinished. Work inside `start/`.

## Run of Show

| Minutes | Activity |
| :--- | :--- |
| 0 to 2 | Read the thread once alone. Mark every owner, decision and open question you find |
| 2 to 7 | Get the summary (Task 1) |
| 7 to 19 | Check claims against the source (Task 2) |
| 19 to 24 | Write the brief (Task 3) and the placement table (Task 4) |
| 24 to 27.5 | Run `check.sh`, fix what it names, share out |

## Task 1: Get the Summary

Copilot path: ask Copilot for the summary and paste its text into `start/source/copilot-summary.md`, then write `Path: copilot` under the title of `claim-check.md`. Fallback path: open `start/source/draft-summary.md` and write `Path: fallback` in the same place. Do not edit `draft-summary.md`: the check fails if it is changed or missing. Any citations Copilot attaches are places to look, not evidence.

## Task 2: Check Every Claim

Split the summary into single claims. Add one row per claim to `start/claim-check.md`, at least eight in total.

1. Find the line in the source that supports the claim. Use `nl -ba` so that your line number matches the file.
2. Copy a short quote from that line into the Evidence column.
3. Mark the verdict: `supported`, `partly` when the source says less or something conditional, or `not-found` when no line supports it. A `not-found` row uses `none` and `-`.
4. Look hardest at owners, dates and anything stated as decided. A flattened open question is `not-found`.
5. If the summary missed a fact you need, add it as its own row from the source.

Expect a good summary to have at least one claim that is not fully supported. If every row says `supported`, reread the thread.

## Task 3: Write the Brief

Fill `start/brief.md`. Each bullet ends with source line references such as `[L30]` and at least one claim ID such as `(C3)` whose verdict is `supported` or `partly`. Keep qualifications: a partly supported claim keeps its condition in the brief. Leave out `not-found` claims. Do not put customer names, personal data, host names or credentials in the brief.

## Task 4: Place Each Detail

Fill `start/placement.md` with at least eight rows covering every detail you handled, including everything you left out. Each detail goes to exactly one destination.

| Destination | What belongs there |
| :--- | :--- |
| `issue` | Confirmed decisions, acceptance criteria, reproduction steps, open questions marked undecided |
| `repository` | Stable conventions that outlast the incident, with the target file named in Reason |
| `nowhere` | Customer names, personal data, credentials, host names, internal URLs, speculation and anything unverified |

The five sensitive details in the thread must each appear in a `nowhere` row. Anything pasted into an issue is visible to everyone with access to that repository. Microsoft sensitivity labels and data loss prevention control what Copilot may read, not what a summary repeats, so this step is yours.

## Task 5: Run the Check

```bash
bash check.sh start
```

The run must show no FAIL. A WARN tells you to reread, and it is not an error. The check confirms that line references exist and quotes are on those lines, that the brief cites checked claims, and that sensitive terms are placed nowhere. On the fallback path it also fails if you mark as `supported` a claim the thread does not support, because the planted errors are known. On the Copilot path it cannot tell whether your verdicts are right. Your partner challenges two of your `supported` rows before you finish.

## No-Licence Fallback Checklist

- Use `start/source/draft-summary.md` as the summary. It is illustrative text, not Copilot output.
- Expect four to five claims that are not fully supported.
- Do the rest unchanged. The check, the brief and the table are identical.

## Levels

| Level | Finish |
| :--- | :--- |
| Basic | `bash check.sh start` shows no FAIL. |
| Intermediate | Basic, and your partner finds no `supported` row whose quote fails to support its claim. |
| Stretch | Draft the one-line rule for `start/repo/AGENTS.md`, keep the file under one page, and explain why the rule waits until the fix merges. |

## Definition of Done

- `bash check.sh start` shows no FAIL and ends with RESULT: all checks passed. A WARN is allowed.
- Every claim row has a verdict, a line and a quote, or `none`.
- No sensitive term is in the brief or in an `issue` or `repository` row.
- You can say which claim you rejected and why.

## Share-Out

Each pair reports one line: the claim that was not supported, the line that showed it, and where you placed the detail you were least sure about.

## Help

Read the failing check message first. Then reread the source around the line named. Open `solution/` last, and compare it with your files rather than copying. `solution/ANSWER-KEY.md` explains each planted error.
