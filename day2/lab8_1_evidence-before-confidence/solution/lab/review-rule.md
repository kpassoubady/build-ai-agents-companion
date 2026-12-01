# Review Rule

Ruleset for the `main` branch. Settings path on GitHub: Settings, Rules, Rulesets. After saving, confirm the ruleset shows Active.

- Required status check name: test (the job id in `.github/workflows/ci.yml`; check whether the picker shows `test` or `CI / test`)
- Required approving reviews: 1
- Require review from Code Owners (yes or no): yes
- Require approval of the most recent push by someone other than the pusher (yes or no): yes
- Second reviewer role (who approves, and why the requester cannot): A teammate with write access who did not assign the work. The requester cannot approve the agent's pull request, and the requester's approval does not count toward the required reviews.
- Approve and run workflows step for Copilot cloud agent pull requests (what the reviewer reads first, then what they click): The reviewer reads the whole diff, starting with anything under `.github/workflows/` and `pom.xml`, and only then clicks Approve and run workflows in the merge box. Until that click the required check has no result and the pull request cannot merge.
- Paths filter on the workflow (yes or no, and why): no. A required check whose workflow is skipped by a path filter stays Pending and blocks merge.
- Escalation: a change outside the allowed path list goes to: the CODEOWNERS owner for that path, and for `.github/workflows/` that is the owner named in `.github/CODEOWNERS`.
