# Context placement

Sort every detail from the thread into exactly one destination: `issue`, `repository` or `nowhere`. This split is a course convention, not Microsoft guidance.

| Detail | Destination | Reason |
| :--- | :--- | :--- |
| The last day of the month is left out because the range uses date.isBefore(endDate) | issue | verified reproduction cause (C1), becomes the problem statement |
| Make the end date inclusive in ReportService | issue | confirmed decision with a named owner, becomes the acceptance criterion |
| Failing boundary tests for 31 Oct and 29 Feb 2028 | issue | confirmed, and each case can be run as a test |
| Marcus owns the fix and Aisha reviews the tests | issue | verified owners (C13, C5) |
| Thursday 05 Nov is a target, not a promise | issue | verified at L54, keep the word target |
| Report date ranges include both end dates | repository | stable convention, goes into repo/AGENTS.md after the fix merges |
| Do we regenerate past months for every customer, and who checks the weekly report | issue | verified as open at L55-56, labelled undecided |
| Lakeside Bakery | nowhere | customer name, not needed to fix the bug |
| Mei Tanaka and 555-0177 | nowhere | personal data of a customer contact |
| reports-stg-01.corp.example.internal | nowhere | internal host name, visible to everyone with repository access once pasted |
| FAKE-KEY-0000-NOT-REAL | nowhere | credential, never paste it, tell the key owner it was posted in email |
| A timezone shift caused it | nowhere | speculation that Marcus ruled out at L20-21 (C2) |
| The weekly report has the same bug | nowhere | unverified until Marcus checks it (C9) |
| Aisha owns the fix | nowhere | wrong claim, Marcus owns it (C4) |
