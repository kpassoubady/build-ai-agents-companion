# Demo: Summarise an Incident Thread, Recap a Meeting, Check the Source

Day 2, Session 9 (Microsoft Copilot for Developer Communication Workflows). Instructor-led. Lean Path about 9 minutes (Outlook 5, Teams 4, prepared mode); full prepared mode about 8 minutes; live mode about 12 minutes plus a meeting held earlier. Slides: "Demo: Outlook Thread Summary" and "Demo: Teams Recap and Settings".

Goal: summarise a prepared incident thread and meeting, then trace every claim in each summary to a line of the supplied text and see which claims, and which sensitive terms, do not belong in an issue.

## Adaptation Note

The demo standards ask for runnable evidence. The Microsoft Copilot half cannot run offline and depends on the delivery account, so the demo has two modes. Live mode runs Microsoft Copilot in Outlook and Teams on the supplied content. Prepared mode uses `summaries/`, which are illustrative texts written for class, not captured Copilot output. The source-boundary check (`ClaimTrace.java`) runs the same way in both modes and is offline Java 21. It is a course-authored tool, not a Microsoft feature. The claim-check method is course design, not Microsoft guidance.

**What `ClaimTrace` does and does not do.** The claims table is hand-built by a person, and so is every verdict in it. The tool does not read the summary to decide what is true. It checks three things: (1) citations, meaning that for each `supported` or `partly` row the quote is on the cited line or lines; (2) coverage, meaning that every bullet of the summary is covered by Claim cells copied word for word from it, and that every claim is in the summary, so a sentence cannot be left out of the table; (3) leaks, meaning that no sensitive term appears in the summary. A wrong verdict with a quote that happens to be on the cited line still passes. Judging the claim is the learner's job.

**Real capture still missing.** No real Microsoft Copilot output is committed. `captures/live-capture-TEMPLATE.md` is a labelled placeholder for the instructor to fill from one live run.

All people, customers, hosts and keys in `source/` are fictional. The "key" is a placeholder string, not a credential.

## Files

| File | Use |
| :--- | :--- |
| `README.md` | This runbook |
| `source/incident-email-thread.txt` | Five-message incident thread. Line numbers are the physical lines |
| `source/teams-transcript.txt` | Transcript of the follow-up incident call |
| `summaries/outlook-thread-summary.md`, `summaries/teams-recap.md` | Prepared example summaries for prepared mode, each with planted errors |
| `claims/email-claims.md`, `claims/transcript-claims.md` | Claim-check tables with line references and quoted evidence |
| `sensitive-terms.txt` | Terms that must not leave the tool |
| `transcription-settings.md` | The three-layer transcription table |
| `ClaimTrace.java` | Offline check of citations, summary coverage and leaks. Does not derive verdicts |
| `run-claim-check.sh` | Short wrapper: `./run-claim-check.sh email` or `transcript` |
| `captures/live-capture-TEMPLATE.md` | Placeholder for one real Copilot capture, to be filled by the instructor |

## Lean Path (about 9 Minutes in Two Slides, the Time the Slides Charge)

Use prepared mode. The slide "Demo: Outlook Thread Summary" carries run-of-show steps 1 and 2 (5 minutes below). The slide "Demo: Teams Recap and Settings" carries steps 3 and 4 (about 4 minutes prepared); it is no longer marked reference only, because the catalog requires the Teams recap. Live mode needs a thread sent and a meeting held earlier, so it is not on the lean path.

| Minutes | Step | What the room sees |
| :--- | :--- | :--- |
| 0 to 1 | 1 (prepared) | Open `summaries/outlook-thread-summary.md`. Learners circle one claim they would paste into an issue |
| 1 to 4 | 2 | Say the table is hand-built, run `./run-claim-check.sh email`, read the two `NOT-IN-SOURCE` rows and the three `LEAK` lines |
| 4 to 5 | | Name the wrong-owner and dropped-condition failures from the table, and say the summaries are not Copilot output |

Teams half (prepared mode): step 3, open `summaries/teams-recap.md` and show `transcription-settings.md` (2 minutes), then step 4, run `./run-claim-check.sh transcript` (2 minutes). Step 5 (break the check) is optional and adds 1 minute. The figures are course estimates: time it once in the pre-class dry run and record the result here. No real Microsoft Copilot output is committed (see the note above), so say plainly that prepared mode is supplied text.

## Before Class

1. Read the licence label in Outlook and in Teams on the delivery account. Write down what the product says. Pages from Microsoft disagree on whether the thread summary needs the paid add-on, so decide here which mode you can run live.
2. Ask the Teams administrator for the Copilot and AllowTranscription values in the meeting policy assigned to the delivery account. Compare with `transcription-settings.md`.
3. Live mode only: send the five messages of `source/incident-email-thread.txt` as one thread between two accounts you control. Leave out the fake key line if mail rules block it. Hold a three-minute Teams meeting where two people read `source/teams-transcript.txt` with the organizer option "During and after the meeting".
4. Terminal: `cd` into this demo folder (`day2/demos/09-copilot-thread-summary-and-recap` in the companion repository). Run `nl -ba source/incident-email-thread.txt` once so you know the line numbers.
5. If you have no licence or the feature is missing, say so and use prepared mode. Do not improvise a licence statement.
6. Once, before the first class: run live mode, fill `captures/live-capture-TEMPLATE.md` with the real output and settings values, and commit it as a dated file. Until then the room has only prepared text.

## Run of Show

1. Outlook thread summary (live 4 minutes, prepared 1). Open the thread and choose "Summary by Copilot" or "Summarize" at the top of the conversation. Read the result aloud. Prepared mode: open `summaries/outlook-thread-summary.md`. Ask the room to circle one claim they would paste into an issue.
2. Trace the claims (3 minutes). The claims table `claims/email-claims.md` is hand-built, and the verdicts are typed. Say so before you run. Run:

   ```bash
   ./run-claim-check.sh email
   ```

   Expected: `RESULT: 10 claims, 8 supported, 0 partly, 2 not found, 0 reference errors, 0 coverage gaps, 3 sensitive terms repeated`, and exit code 1.

   Why exit 1 is expected: the script exits 1 for any reference error, coverage gap or `LEAK`. Here the three `LEAK` lines cause it. `NOT-IN-SOURCE` rows do not change the exit code, because they are findings the table records correctly. `WELL-FORMED` means the quote is on the cited line, not that the claim is right. C6 (the first upload saved no rows) and C7 (a rollback) have no line: line 24 says the first upload was not checked, and nothing mentions a rollback. Three sensitive terms appear in the summary even though the source supports them.

3. Teams recap (live 3 minutes, prepared 2). Open the meeting, then the Recap tab. It appears only if transcription was on. Prepared mode: open `summaries/teams-recap.md`. Show `transcription-settings.md` and say which of the three layers you confirmed. Ask which option would leave no recap tab.
4. Trace the recap (2 minutes). Run:

   ```bash
   ./run-claim-check.sh transcript
   ```

   Expected: `RESULT: 9 claims, 5 supported, 2 partly, 2 not found, 0 reference errors, 0 coverage gaps, 0 sensitive terms repeated`, and exit code 0 (no leak, no gap). T6 turns "not decided yet" into a decision, T8 gives the wrong owner, and T3 and T4 drop a condition. The tool does not find these: the person who built the table did, and the tool recorded them.
5. Break the check (optional, 1 minute). Do one of these and rerun `./run-claim-check.sh email`:
   - Change a line number in `claims/email-claims.md` to one that does not hold the quote. The check reports an `ERROR` for that claim.
   - Delete the C7 row. The check reports `UNCOVERED` for the rollback sentence, because the summary says it and the table no longer covers it.
   Undo your edit afterwards.

Timing: prepared mode is steps 1 (1 min), 2 (3), 3 (2), 4 (2), about 8 minutes. Live mode is 4 + 3 + 3 + 2, about 12 minutes, plus a meeting held earlier and a thread sent earlier. Step 5 adds 1 minute in either mode.

## What Learners Should Observe

- Every kept claim has a line number and a quote that is actually on that line, and the tool checks that quote.
- The table is hand-built. The tool makes it complete (every summary sentence has a row) but does not judge the verdicts.
- Wrong owners, flattened open questions and dropped conditions are the common failures.
- A claim can be supported by the source and still not belong in an issue.
- Whether the recap tab exists depends on three settings, not on the user's licence alone.

## If Something Fails

- No Copilot summary option: use prepared mode and say plainly that the summaries are not Copilot output.
- Live summary differs from the prepared one: that is expected. Save it as bullets in a new file, copy each sentence word for word into the Claim column of a new claims file, find the line with `nl -ba`, and run `java ClaimTrace.java SOURCE CLAIMS SUMMARY sensitive-terms.txt`. A paraphrased claim shows up as `ORPHAN` and `UNCOVERED`.
- No Recap tab: check the three layers in order, then the organizer option used for that meeting.
- `java` not found: install JDK 21 and rerun from the repository root.
- Live Copilot may include numbered citations in Outlook on Windows, web and Mac. Treat them as a place to look, not as the check.
