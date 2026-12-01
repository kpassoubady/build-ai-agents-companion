# Verification and Governance for Agent Changes

Reference for requiring evidence before an agent-written change merges, and for designing the merge gate that enforces it.

---

## Evidence Before Confidence

An agent that reports "all tests pass" has made a claim, not produced evidence. In dotnet/runtime, Stephen Toub noted that the agent could not validate some changes itself and that someone had to relay CI failures back to it. Evidence is a result you can rerun: a failing test you watched fail, a full suite you ran afterwards, and a diff you read.

## An Instruction Is Not a Gate

A sentence in an instruction file that says "run the tests before you finish" asks the model to behave. Nothing stops a pull request when the model skips the step or misreports the result. A GitHub Actions job runs on GitHub, outside the agent's control, and a required status check blocks the merge button while that job is red.

## Hooks Help, Actions Decides

VS Code agent hooks are in preview and might change before general availability. A hook runs a command at a point such as before a tool call, and it can deny that call. The documentation states that a command hook which times out proceeds, so it fails open, and that hooks are not substitutes for enforced permissions or enterprise controls. Use hooks as local guardrails for fast feedback. Treat GitHub Actions with a required check as the authoritative merge gate.

## Workflows on Copilot Cloud Agent Pull Requests

By default, workflows do not run automatically when the Copilot cloud agent pushes to a pull request. A person with write access reads the diff, checking `.github/workflows/` first, and clicks Approve and run workflows in the merge box. Until then a required check has no result and the pull request cannot merge. Keep this approval on, because workflows can reach secrets.

## Reviews, Owners, and Allowed Paths

The person who asked the agent to open the pull request cannot approve it, and that person's approval does not count toward required reviews. Name a second reviewer role before you start. CODEOWNERS on `.github/workflows/` makes a change to the gate itself need the owner's approval. Defining an allowed path list and escalating anything outside it to an owner is a course design built on CODEOWNERS, not a GitHub feature of that name.

| Surface | What it does | Limit |
| :--- | :--- | :--- |
| **Instruction file** | Asks the model to test | Cannot block a merge |
| **Agent hook** | Denies a tool call locally | Preview, fails open on timeout |
| **Required check** | Blocks merge until the job passes | Needs the run approved on agent pull requests |
| **CODEOWNERS** | Requires the owner's review of listed paths | Needs the rule "Require review from Code Owners" |

## Retry Limits and the Red Step

Tell the agent to stop after two repair attempts and report. Two is a course convention, because no documented platform cap exists, so you enforce it by watching the attempt count. Agent Merge "Watch and fix" can loop on failing workflows, and the lab leaves it off. Write the failing test yourself and watch it fail for the right reason. In one small experiment, Birgitta Böckeler found agents sometimes skipped or faked the red step and saw no clear quality gain from test-first, so the red step proves your test, not the agent.

## What Can Go Wrong

A path filter on the workflow leaves a required check Pending forever, so keep the job free of `paths:` filters. A skipped required check counts as passing. A solo participant cannot satisfy a review rule alone. Confirm that your ruleset shows Active before you rely on it.
