# Plan Score: Top Expenses

Scale for each criterion:

- 2: a plan step implements it and a plan test checks it.
- 1: the plan mentions it but leaves out a detail or a test.
- 0: nothing in the plan addresses it.

## Round 1

Scored against specification v1 and the plan under "Plan after specification v1".

| # | Criterion (short) | Plan step | Score | Note |
| :--- | :--- | :--- | :--- | :--- |
| 1 | At most n expenses | Steps 3 and 5 | 2 | limit(n) and a named test |
| 2 | Largest amount first | Steps 3 and 5 | 2 | comparator and a named test |
| 3 | Invalid n rejected | Step 4 | 1 | no exception type, no message, no test |
| 4 | Stored expenses unchanged | none | 0 | no step and no test, even though a stream would be safe |

Total: 5 of 8

## Spec Change

- Criterion 3 became criterion 4: it now names `IllegalArgumentException` and the message text, so a test can assert it. The repair belongs in the specification because a chat reply would not survive into the next plan or into review.
- Criterion 4 became criterion 6: it now says to compare `list()` before and after, so the plan needs a test step.
- New criterion 3 (equal amounts) and new criterion 5 (fewer than n): the v1 plan sorted and limited without saying what happens on ties or on a short list, and v1 gave the plan nothing to be scored against.

## Round 2

Scored against specification v2 and the plan under "Plan after specification v2".

| # | Criterion (short) | Plan step | Score | Note |
| :--- | :--- | :--- | :--- | :--- |
| 1 | At most n expenses | Steps 4 and 5 | 2 | limit(n) and a named test |
| 2 | Largest amount first | Steps 4 and 5 | 2 | comparator and a named test |
| 3 | Ties by earliest date | Steps 4 and 5 | 2 | thenComparing(date) and a named test |
| 4 | n below 1 rejected | Steps 3 and 5 | 2 | exception type and message in the step |
| 5 | Fewer than n, or none | Steps 4 and 5 | 1 | test covers fewer than n, no test for the empty case |
| 6 | list() unchanged | Steps 4 and 5 | 2 | before and after comparison test |

Total: 11 of 12

Remaining gap: criterion 5 has no test step for an empty repository. Only one revision is allowed in this lab, so the gap is recorded here instead of fixed.
