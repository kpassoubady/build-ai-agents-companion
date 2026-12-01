# PLACEHOLDER: live Microsoft Copilot capture (not yet captured)

**This file is a template. It contains no Microsoft Copilot output.** The texts in `summaries/` are written for class, not captured from Copilot. The instructor still has to run live mode once, paste the real output below, and commit the filled file as `live-capture-YYYYMMDD.md`. Until that is done, nothing in this folder shows what Copilot actually returns.

Fill in every field. Leave a field as `NOT RECORDED` rather than guessing. Source texts are fictional, so the capture can be committed as is. Do not paste anything from a real mailbox or meeting.

## Capture record

| Field | Value |
| :--- | :--- |
| Date of capture | `YYYY-MM-DD` |
| Captured by | `instructor initials` |
| Licence label read in Outlook (copy the product text) | `NOT RECORDED` |
| Licence label read in Teams (copy the product text) | `NOT RECORDED` |
| Outlook client and version (Windows, Mac, web) | `NOT RECORDED` |
| Teams client and version | `NOT RECORDED` |
| Menu label used ("Summary by Copilot" or "Summarize") | `NOT RECORDED` |
| Meeting policy `Copilot` value (from the Teams administrator) | `NOT RECORDED` |
| Meeting policy `AllowTranscription` value | `NOT RECORDED` |
| Organizer option used | `During and after the meeting` |
| Source used | `source/incident-email-thread.txt`, `source/teams-transcript.txt` |

## Outlook thread summary, verbatim

```text
PASTE THE OUTLOOK SUMMARY EXACTLY AS RETURNED. Include any numbered citations.
```

## Teams recap, verbatim

```text
PASTE THE TEAMS RECAP EXACTLY AS RETURNED.
```

## After pasting

1. Save the Outlook text as `summaries/live-outlook-thread-summary.md` and the recap as `summaries/live-teams-recap.md`, one bullet per sentence.
2. Copy `claims/email-claims.md` to `claims/live-email-claims.md` and rebuild the table by hand from the live text. Copy each sentence word for word into the Claim column.
3. Run `java ClaimTrace.java source/incident-email-thread.txt claims/live-email-claims.md summaries/live-outlook-thread-summary.md sensitive-terms.txt` and record the RESULT line here: `NOT RECORDED`.
4. Delete the PLACEHOLDER heading and this instruction block.
