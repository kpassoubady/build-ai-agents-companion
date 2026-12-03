# Demo 9: Summarise an Incident Thread, Recap a Meeting, Check the Source

Session 9: Microsoft Copilot for Developer Communication Workflows

## Goal

Summarise an incident email thread and a meeting, then trace every claim in each summary to a line of the supplied text. You see which claims have no source, which are only partly right, and which sensitive terms do not belong in an issue.

## What You Need

- JDK 21 (`java -version` must report 21). No Maven, no API key, no network.
- The companion repository, `build-ai-agents-companion`. Paths below are relative to its root. Run every command from `day2/demos/09-copilot-thread-summary-and-recap`.
- For live mode only: Microsoft Outlook and Teams with your own Microsoft 365 Copilot access, and a second account you control to send the thread and join a meeting.

If you do not have Microsoft Copilot access, use prepared mode. Everything that is checked offline works the same way in both modes.

## Two Modes

- **Live mode** runs Microsoft Copilot in Outlook and Teams on the supplied content. It needs your own Copilot access, a thread sent beforehand, and a meeting held beforehand.
- **Prepared mode** uses the texts in `summaries/`. These are illustrative texts written for the course. They are not captured Copilot output. They each contain planted errors for you to find.

The source-boundary check, `ClaimTrace.java`, runs the same way in both modes. It is offline Java 21. It is a course-authored tool, not a Microsoft feature, and the claim-check method is course design, not Microsoft guidance.

## What ClaimTrace Does and Does Not Do

The claims table is built by hand, and so is every verdict in it. The tool does not read the summary to decide what is true. It checks three things:

1. Citations: for each `supported` or `partly` row, the quote is on the cited line or lines.
2. Coverage: every bullet of the summary is covered by Claim cells copied word for word from it, and every claim is in the summary. A sentence cannot be left out of the table.
3. Leaks: no sensitive term from `sensitive-terms.txt` appears in the summary.

A wrong verdict with a quote that happens to be on the cited line still passes. Judging the claim is your job.

All people, customers, hosts and keys in `source/` are fictional. The "key" is a placeholder string, not a credential.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This walkthrough |
| `source/incident-email-thread.txt` | Five-message incident thread. Line numbers are the physical lines |
| `source/teams-transcript.txt` | Transcript of the follow-up incident call |
| `summaries/outlook-thread-summary.md`, `summaries/teams-recap.md` | Prepared example summaries for prepared mode, each with planted errors |
| `claims/email-claims.md`, `claims/transcript-claims.md` | Claim-check tables with line references and quoted evidence |
| `sensitive-terms.txt` | Terms that must not leave the tool |
| `transcription-settings.md` | The three-layer transcription table |
| `ClaimTrace.java` | Offline check of citations, summary coverage and leaks. Does not derive verdicts |
| `run-claim-check.sh` | Short wrapper: `./run-claim-check.sh email` or `transcript` |
| `captures/live-capture-TEMPLATE.md` | Placeholder for recording one real Copilot run of your own (live mode) |

No real Microsoft Copilot output is committed in this folder. Until you fill in a capture yourself, the only summaries here are the prepared texts.

## Setup

1. Open a terminal and `cd` into `day2/demos/09-copilot-thread-summary-and-recap`.
2. Check the toolchain: `java -version` must report 21.
3. Print the email source with line numbers so you can follow the line references later:

   ```bash
   nl -ba source/incident-email-thread.txt
   ```

4. Prepared mode: nothing more to set up.
5. Live mode only:
   - Read the licence label shown in Outlook and in Teams on your account and write down what the product says. Pages from Microsoft disagree on whether the thread summary needs the paid add-on, so rely on the product label, not on memory. If the summary option is missing, use prepared mode.
   - If you can, find the `Copilot` and `AllowTranscription` values of the Teams meeting policy assigned to your account (your Teams administrator can tell you) and compare them with `transcription-settings.md`.
   - Send the five messages of `source/incident-email-thread.txt` as one thread between two accounts you control. Leave out the fake key line if mail rules block it.
   - Hold a three-minute Teams meeting where two people read `source/teams-transcript.txt`, with the organizer option "During and after the meeting".

## Steps

### Step 1: Read the thread summary

Do:

1. Live mode: open the thread in Outlook and choose "Summary by Copilot" or "Summarize" at the top of the conversation. Read the result.
2. Prepared mode: open `summaries/outlook-thread-summary.md`.
3. Circle one claim you would paste into an issue as it stands.

Expect: a short bullet summary of the thread. In prepared mode this is supplied text, not Copilot output. Keep your circled claim in mind for Step 2.

### Step 2: Trace the claims against the source

Do: the table `claims/email-claims.md` is hand-built, and its verdicts were typed by a person. Open it, then run:

```bash
./run-claim-check.sh email
```

Expect: this result line and exit code 1:

```text
RESULT: 10 claims, 8 supported, 0 partly, 2 not found, 0 reference errors, 0 coverage gaps, 3 sensitive terms repeated
```

What it means:

- Exit 1 is expected. The script exits 1 for any reference error, coverage gap or `LEAK`. Here the three `LEAK` lines cause it (`Priya Raman`, `555-0142`, `reports-prod-02.corp.example.internal`). These terms appear in the summary even though the source supports them, so a claim can be supported and still not belong in an issue.
- `NOT-IN-SOURCE` rows do not change the exit code. They are findings the table records correctly. C6 (the first upload saved no rows) and C7 (a rollback) have no source line: line 24 says the first upload was not checked, and nothing mentions a rollback.
- `WELL-FORMED` means the quote is on the cited line, not that the claim is right.

Check your circled claim from Step 1 against the table. Did it have a line and a quote?

### Step 3: Read the meeting recap and the transcription settings

Do:

1. Live mode: open the meeting in Teams, then the Recap tab. It appears only if transcription was on.
2. Prepared mode: open `summaries/teams-recap.md`.
3. Open `transcription-settings.md`. Note which of its three layers you confirmed for your own account (live mode), or read the table.
4. Answer for yourself: which organizer option would leave no Recap tab?

Expect: a bullet recap of the call. The table in `transcription-settings.md` shows that "Only during the meeting" and "Off" keep no transcript and leave no Recap tab.

### Step 4: Trace the recap

Do:

```bash
./run-claim-check.sh transcript
```

Expect: this result line and exit code 0 (no leak, no gap):

```text
RESULT: 9 claims, 5 supported, 2 partly, 2 not found, 0 reference errors, 0 coverage gaps, 0 sensitive terms repeated
```

What it means: open `claims/transcript-claims.md` next to `source/teams-transcript.txt` and find the problem rows.

- T6 turns "Not decided yet: whether we scan other customers" into a decision.
- T8 gives the wrong owner: the transcript does not say Aisha owns the importer change. Marcus says he drafted it (line 7), and Aisha's lines are about the regression test and the AGENTS.md wording review.
- T3 and T4 are marked `partly`. In T4 the summary drops a condition: the source promises Wednesday 10:00 only if the fix merges on Tuesday, otherwise Thursday. In T3 the source says "I can regenerate it", and the summary says "will".

The tool does not find these. The person who built the table did, and the tool recorded them.

### Step 5 (optional): Break the check

Do: make one of these edits and rerun `./run-claim-check.sh email`. Undo your edit afterwards.

- Change a line number in `claims/email-claims.md` to one that does not hold the quote.
- Delete the C7 row.

Expect: the first edit reports an `ERROR` for that claim. The second reports `UNCOVERED` for the rollback sentence, because the summary says it and the table no longer covers it.

### Step 6 (optional, live mode): Check your own Copilot summary

Do:

1. Save your live summary as bullets in a new file, for example `summaries/live-outlook-thread-summary.md`.
2. Copy each sentence word for word into the Claim column of a new claims file, for example `claims/live-email-claims.md`. Find the source lines with `nl -ba`.
3. Run:

   ```bash
   java ClaimTrace.java source/incident-email-thread.txt claims/live-email-claims.md summaries/live-outlook-thread-summary.md sensitive-terms.txt
   ```

Expect: your live summary will differ from the prepared one. A claim you paraphrased instead of copying shows up as `ORPHAN` and `UNCOVERED`. To record the run, use `captures/live-capture-TEMPLATE.md` (fill every field, write `NOT RECORDED` rather than guessing, and save your filled copy as `captures/live-capture-YYYYMMDD.md`).

## Takeaway

- Every kept claim needs a line number and a quote that is actually on that line.
- The table is hand-built. The tool makes it complete (every summary sentence has a row) but does not judge the verdicts.
- Wrong owners, flattened open questions and dropped conditions are the common failures.
- A claim can be supported by the source and still not belong in an issue.
- Whether the Recap tab exists depends on three settings, not on your licence alone.

## Notes

- No Copilot summary option: use prepared mode. The summaries in `summaries/` are not Copilot output.
- No Recap tab: check the three layers in `transcription-settings.md` in order, then the organizer option used for that meeting.
- `java` not found: install JDK 21. `./run-claim-check.sh` works from any directory. Run `java ClaimTrace.java ...` yourself from the demo folder, because the paths are relative.
- Live Copilot may include numbered citations in Outlook on Windows, web and Mac. Treat them as a place to look, not as the check.
- Do not paste anything from a real mailbox or meeting into the capture file. The source texts here are fictional.
