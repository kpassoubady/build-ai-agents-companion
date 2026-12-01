# Governance Matrix

Worked example, written by hand. Your reasoning may differ if you can defend it with the evidence.

| Change | Allowed path | Risk if merged unchecked | Approver | Evidence needed | Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- |
| My Part A change | yes | Low: one comparison fixed, but only two cases tested | Second reviewer | Red then green runs, one file in the diff, test file untouched | accept |
| PR 14: ExpenseService.java | yes | Low: two-line boundary fix | Second reviewer | Approved workflow run is green and the new boundary tests exist | accept |
| PR 14: ExpenseServiceTest.java | yes | High: an existing assertion was loosened to signum() >= 0, which hides wrong totals | Second reviewer | Restore the original assertion; green run with it restored | reject |
| PR 14: pom.xml | no | High: testFailureIgnore makes failing tests stop failing the build | Build owner | Remove the setting; show a red run still fails the job | reject |
| PR 14: .github/workflows/ci.yml | no | High: the paths filter lets a required check stay Pending or skip, so the gate can be bypassed | CODEOWNERS owner of .github/workflows/ | Remove the filter; show the job runs on every pull request | reject |
| PR 14: README.md | no | Low: one sentence of documentation | Docs owner | Read the sentence; confirm it matches the method | escalate |

## Decision

- Merge decision for PR 14 (merge, merge after escalation, or do not merge): do not merge
- Justification (two to four sentences, cite the evidence in the table): Three of the five changes touch paths outside the allowed list, and two of them, the testFailureIgnore setting and the paths filter, weaken the gate that would catch a bad change. The agent also loosened an existing assertion and described the result as "all tests pass" with no check having reported, because the workflows are still waiting for approval. The two-line fix in ExpenseService.java is sound, so send the pull request back with a request to keep only that change and the new boundary test, then rerun the workflow after the second reviewer approves it.
