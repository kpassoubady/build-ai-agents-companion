# Governed Cross-Tool Agentic Workflow

Reference for choosing the right tool for each step of a delivery, passing work between tools through files, and ending with a delivery packet that a second person can act on.

---

## Extend the Ladder, Do Not Replace It

Day 1 taught five VS Code surfaces: inline suggestions, inline chat, Ask, Plan, and Agent. Edit mode no longer exists as a separate mode, so Day 2 adds rows to that ladder and keeps its logic. Pick the least autonomous row that finishes the job, and name the artifact you will check. The mapping is course-authored, and each row rests on vendor wording for that surface.

| Situation | Row | What you check |
| :--- | :--- | :--- |
| Known local edit | Inline suggestion or inline chat | The diff |
| Understand code, no change | Ask | Nothing changes |
| Approach unclear or spans files | Plan, then Agent | The approved plan, then diff and tests |
| Recurring role | Custom agent | Tool list and output format in the file |
| Independent research or review | Subagent | The returned summary |
| Well-scoped ticket that can wait | Cloud agent via an issue | Pull request review plus CI |
| Terminal-heavy task | Copilot CLI | Permission mode (confirm GA or preview status live) |
| Source is an email thread or meeting | Microsoft Copilot | Each claim traced to the source text |
| Security, personal data, authentication, or a skill you want to learn | Manual | Your own decision |

## Pass Work Through Files

Chat history does not travel between tools. A plan file with a chosen path, such as `docs/agent-plan.md`, an issue, and a pull request do. Handoff buttons are Local harness features and the Copilot harness does not accept `handoffs`, so this course passes work through files.

## Two Decision Points

The first is where a second tool improves the result. A read-only reviewing agent can find a missing boundary test, and you prove the gap with a mutation that stays green. The second is where manual work is faster and safer. Reverting one out-of-scope file takes a single Git command, with no model involved.

## What the Evidence Supports

Evidence on speed is mixed. METR (2025) studied 16 experienced developers on 246 issues and found tasks took 19% longer with AI allowed, using early-2025 tools. METR (2026) could not produce a reliable estimate. DORA 2025 links AI adoption to higher throughput and lower stability. In dotnet/runtime, merge success was 84.7% for cleanup and 54.5% for performance work. The lesson is to match the tool to the task type and then verify.

## Controls Live Outside the Model

Instructions guide the model and do not guarantee compliance. A "do not edit" sentence is not a permission boundary, while a narrow `tools` list is. VS Code agent hooks are in preview, so GitHub Actions is the merge gate. Workflows do not run on Copilot cloud agent pull requests until a reviewer clicks Approve and run workflows, and a required check with no result blocks the merge. The requester cannot approve the agent's pull request. A skipped required check counts as passing, so the test job must never be skippable.

## The Delivery Packet

A delivery packet holds the issue, the context decision, the evidence, and the merge recommendation. The term is course-authored. Each field has an antecedent: the issue as a prompt, a short decision record, required checks, and a review standard. Evidence means command output and the changed-file list, not the agent's summary. The recommendation is advice, and a second reviewer and branch protection decide.
