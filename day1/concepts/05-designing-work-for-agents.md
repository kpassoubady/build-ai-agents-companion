# Designing Work and Issues for Agents

Reference for slicing a broad feature into agent-sized work and writing a GitHub issue that the Copilot cloud agent can execute and you can verify.

---

## An Issue Is a Prompt

GitHub advises treating the issue you assign to Copilot as a prompt. The agent reads the issue text when you assign it and starts from there. It needs a clear problem statement, complete acceptance criteria, and direction on which files to change. Exact paths are optional because the agent can search the code. Comments added to the issue after assignment are not seen by the agent, so new requirements belong in a comment on the pull request instead.

## Write the Template for the Agent

HTML comments in an issue are not passed to the agent. Hint text written as an HTML comment in a template is invisible to the agent. Put every instruction in visible text, and keep headings such as Assumptions, Allowed files, Acceptance criteria, and Non-goals as ordinary Markdown. Assumptions and non-goals are course conventions rather than GitHub requirements.

## Slice the Work

GitHub's WRAP guidance asks for atomic tasks, because the agent handles small, well-defined work best and each pull request is then easier to review. A usable slice has bounded scope, a testable outcome, and a named dependency on any earlier slice. One task produces one branch and one pull request, so a slice that needs two pull requests is two slices. Because later issue comments are not seen, merge the first pull request before assigning a slice that depends on it. That sequencing is a course inference, not a documented rule.

## Choose Who Does Each Slice

| Slice type | Owner | Reason |
| :--- | :--- | :--- |
| **Agent-only** | Copilot | Repetitive, well specified, checkable by a command |
| **Human-only** | Developer | Product decisions, security, ambiguity, cross-repository impact |
| **Collaborative** | Both | Agent drafts, developer decides wording or design and pushes fixes |

GitHub's guidance suggests avoiding delegation of security-sensitive, production-critical, and open-ended work. Lab 5.1 uses a plain Java change that suits agent-only delegation.

## Testable Criteria and a Recovery Path

A criterion is testable when a command gives a pass or fail answer. In this course each criterion carries a command that runs locally, usually a `mvn -q test` variant. A phrase such as "should be fast" gives the reviewer nothing to run, so the issue is rejected until it is rewritten.

Plan the recovery path before you assign. Options include reviewing on a branch before a pull request, commenting `@copilot` on the pull request, pushing your own commits to the branch, or closing the pull request and re-slicing. In dotnet/runtime, Stephen Toub reported higher merge rates for pull requests where a human pushed commits.

## Evidence and Its Limits

Toub's March 2026 post covers one Microsoft repository written mostly in C#, and it comes from the vendor ecosystem. It reports that success varied by task type and rose after the team improved the environment and instruction files. Treat these as lessons about issue quality and setup, and do not expect the same rates in a Java repository.

## Checking Your Issue

Before assigning, run each criterion command and confirm it executes, confirm the allowed files exist, and check that no guidance hides in an HTML comment.
