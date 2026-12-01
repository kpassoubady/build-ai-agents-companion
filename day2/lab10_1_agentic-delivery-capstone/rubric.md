# Lab 10.1 Rubric: Delivery Packet

Score each row 0, 1, or 2. A pass is 8 of 12 with no zero in the Evidence or Recommendation rows. `check.sh` covers the mechanical parts of each row, and the reviewer covers the judgment column. Solo participants use the second-reviewer checklist at the end and say so in the packet.

| Row | 0 | 1 | 2 | What `check.sh` already covers |
| :--- | :--- | :--- | :--- | :--- |
| Brief check | Recap used as written | Some claims traced | All four claims traced, wrong ones corrected in the issue | Verdicts for S1 to S4 (S3 may be contradicted or not in source, citing 00:02:44) |
| Issue | Vague or untestable | Testable but wide, or missing a non-goal | Three observable criteria with commands, one red first, exact-limit case, narrow file list | Sections, three commands, allowed files, email non-goal |
| Context decision | Everything in one file, or task text in a context file | Right files, thin reasons | Each rule in one file with a reason chosen from the packet's list, one cost named in the consequence | Placement of C1 to C7, no duplicates, size |
| Plan and run | No plan, or approved without reading | Plan approved, scope loosely held | Plan read against the issue, approved by a person, one bounded run, a stop at two failed attempts | Plan file and its STATUS line |
| Evidence | Agent summary quoted | Some numbers from commands | Every number from a command you ran, red step confirmed yourself, diff list compared with the allowed files | Field values, scope comparison, real mvn and probe results with `--maven` |
| Recommendation | A verdict with no reasons | Reasons not tied to evidence | Label fits the evidence, reasons cite packet lines, follow-ups named, framed as advice | Label set and consistency with CI, scope, probe. CI `not run` is accepted in class, so the reasons should name it as a follow-up |

## Second-reviewer checklist

A second person (or you in a second role) answers these without opening the agent's chat.

1. Can you rebuild the decision from the packet alone?
2. Does every number in section 4 match a command you can run in under a minute?
3. Does any changed file sit outside the issue's allowed list?
4. Would the recommendation change if CI had not run? If yes, is that said?
5. Is anything in the packet that should be nowhere (a personal detail, an unsupported claim)?

The reviewer records approve, approve with follow-ups, reject, or escalate. The requester cannot approve their own agent's pull request, so a solo run records the role-play and nothing more.
