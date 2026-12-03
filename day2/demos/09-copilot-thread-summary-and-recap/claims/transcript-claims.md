# Claim check: Teams meeting recap

Source: `source/teams-transcript.txt`. Line numbers are physical lines of that file.

This table is hand-built by the course author. Each Claim cell is copied word for word from one sentence of the summary, so `ClaimTrace` can check that no sentence is left without a row. The Verdict column is typed by a person.

| ID | Claim | Source line | Evidence | Verdict |
| :--- | :--- | :--- | :--- | :--- |
| T1 | The importer change rejects a file whose SHA-256 hash was already imported for the same customer. | 7 | It rejects a file when its SHA-256 hash was already imported for the same customer | supported |
| T2 | Aisha's regression test uploads the same file twice and is currently red. | 8 | The regression test is red as expected. It uploads the same file twice | supported |
| T3 | Marcus will regenerate the October report once the importer fix merges. | 10 | I can regenerate it | partly |
| T4 | The customer is promised the report on Wednesday at 10:00. | 12 | Promise Wednesday 10:00 only if the fix merges on Tuesday | partly |
| T5 | A file with one extra row is not caught, and the team accepted that as a known gap. | 13-14 | Hashing the whole file will not catch a file that has one extra row | supported |
| T6 | The team decided to scan other customers for the same problem. | none | - | not-found |
| T7 | Dana checks the support queue for similar tickets by Tuesday noon. | 15 | check the support queue for similar tickets by Tuesday noon | supported |
| T8 | Aisha owns the importer change. | none | - | not-found |
| T9 | A rule that importers must be idempotent goes into AGENTS.md once the fix merges, with Aisha reviewing the wording. | 16-17 | put the rule in once the fix merges. Aisha reviews the wording | supported |
