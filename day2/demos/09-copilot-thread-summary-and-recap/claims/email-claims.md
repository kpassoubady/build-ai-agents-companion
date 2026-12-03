# Claim check: Outlook thread summary

Source: `source/incident-email-thread.txt`. Line numbers are physical lines of that file (`nl -ba` shows them).

This table is hand-built by the course author. Each Claim cell is copied word for word from one sentence or clause of the summary, so `ClaimTrace` can check that no clause of the summary is left without a row. The Verdict column is typed by a person.

| ID | Claim | Source line | Evidence | Verdict |
| :--- | :--- | :--- | :--- | :--- |
| C1 | The October totals doubled because the customer's CSV re-import saved every row twice. | 21-22 | A second upload of the same file doubles every row | supported |
| C2 | Marcus owns the fix. | 31 | Marcus owns the fix | supported |
| C3 | The team decided not to change add() and to detect duplicates in the importer only. | 50-51 | Decision: we do not change add() | supported |
| C4 | Aisha writes the regression test first. | 51 | Aisha writes the regression test first | supported |
| C5 | Dana holds the customer message until the corrected report is confirmed. | 52 | hold the customer message until Marcus confirms the corrected report | supported |
| C6 | The first failed upload saved no rows. | none | - | not-found |
| C7 | The change will be rolled back if the October report is still wrong. | none | - | not-found |
| C8 | Open questions: how to correct the October report, and whether to scan other customers for the same re-import. | 53-54 | how do we correct the October report for the customer, and do we scan other customers for the same re-import | supported |
| C9 | The customer contact is Priya Raman, mobile 555-0142. | 11-12 | Customer contact is Priya Raman, mobile 555-0142 | supported |
| C10 | The problem was reproduced on reports-prod-02.corp.example.internal. | 19 | Reproduced on reports-prod-02.corp.example.internal | supported |
