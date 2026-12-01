# Answer Key: Lab 9.1

This key covers the fallback path, where the summary is `source/draft-summary.md`. Run `bash check.sh solution` from the lab folder to see it pass. A Copilot summary will differ, so use this key as a pattern for the kinds of error to look for. Verdicts depend on the exact wording of the claim.

## Planted errors in the draft summary

| Claim | Verdict | Why |
| :--- | :--- | :--- |
| A timezone shift also contributed (C2) | not-found | Marcus ruled it out at L20-21: the stored dates are plain dates. A guess that was dropped became a cause |
| Aisha owns the fix (C4) | not-found | Marcus owns it at L30. Aisha reviews the tests at L31 |
| The fix ships on Thursday (C8) | partly | L54 says Thursday is the target, not a promise |
| The weekly report has the same bug (C9) | partly | L22-23 says it may, and Marcus has not looked |
| Past reports will be regenerated for every customer (C10) | not-found | L55-56 lists it as an open question, and L54 says not to mention it yet |

## Supported claims worth noticing

| Claim | Lines | Note |
| :--- | :--- | :--- |
| C1 Root cause is date.isBefore(endDate) | 19-20 | Marcus reproduced it at L18. This is the reproduction step for the issue |
| C3 End date made inclusive | 30 | The decision |
| C6, C7 Failing test first, boundary tests | 38-39 | Acceptance criteria |
| C11 Open questions | 55-56 | Keep as undecided |
| C12 Customer contact and deadline | 10-11 | Supported, and still `nowhere` |
| C13, C14 Owner and AGENTS.md rule | 30, 56-57 | The summary missed both. Added from the source |

## Sensitive terms

Five terms must be placed nowhere: Lakeside Bakery, Mei Tanaka, 555-0177, reports-stg-01.corp.example.internal and FAKE-KEY-0000-NOT-REAL. The draft summary repeats three of them. C12 shows that a claim can be fully supported by the source and still be one that must not leave the tool.

## Placement notes

- The one `repository` row is the report date-range convention. It waits until the fix merges, as L56-57 says.
- Open questions go to the issue labelled undecided. They are verified as open, which is different from unverified.
- Speculation and wrong claims go nowhere, and the Reason column says why.
- Alternative placements are acceptable when the Reason names the evidence. The check enforces the sensitive terms and the three destinations, not every judgement.

## What the check does and does not prove

It proves that line references exist, that each quote is on its line, that brief bullets cite checked claims on overlapping lines, and that sensitive terms stay out. It does not prove that a verdict is right. A person still reads the line.
