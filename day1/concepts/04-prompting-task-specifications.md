# Prompting Patterns as Task Specifications

Reference for turning a vague feature request into a task specification that Copilot agent mode can plan against and you can verify.

---

## Why a Request Is Not a Specification

A request such as "add a way to see spending by month" leaves the agent to guess the inputs, the edge cases, and the definition of done. Agent mode will still produce a confident plan, but nothing tells you whether the plan covers what you meant. VS Code guidance asks for specific inputs, outputs, and constraints, and for test cases or acceptance criteria so the agent can check its own work. GitHub's guidance for Copilot tasks likewise asks for a clear problem description and complete acceptance criteria. A task specification is the smallest document that supplies those things.

## The Five Parts

| Part | What it states | Source |
| :--- | :--- | :--- |
| **Goal** | The problem and the user-visible outcome | VS Code and GitHub docs |
| **Constraints** | Files, packages, and behavior that must not change | GitHub docs, `agents.md` study |
| **Acceptance criteria** | Numbered, individually testable statements | VS Code and GitHub docs |
| **Verification commands** | Exact commands with flags, such as `mvn -q test` | `agents.md` study |
| **Stop conditions** | When the agent must stop and ask instead of continuing | Course convention (unsourced for Copilot) |

Numbering matters because it lets you score a plan criterion by criterion. A plan that never mentions criterion 3 is visibly incomplete, while a plan scored against a paragraph of prose is not.

## A Missing Criterion Becomes a Missing Step

Agents plan against what is written. If the specification says nothing about an empty month, the plan has no step for it, and the code will probably not handle it. This is a pattern you will observe in the demo, not a published finding. The practical habit is to read the plan before any code is written and mark each numbered criterion as covered, partly covered, or missing.

## Where Reusable Specifications Live

Keep a specification as a repository document, for example `docs/specs/monthly-totals.md`, or convert it to an agent skill. Prompt files (`*.prompt.md`) run only in the Local harness in VS Code. The Local harness was deprecated in VS Code 1.146 and is scheduled for removal in February 2027. Copilot harness sessions do not load prompt files, and the VS Code documentation says to convert them to skills. GitHub Docs still describes prompt files as public preview, so the two vendor pages are out of step. This course follows the VS Code pages.

## Right-Sizing

Spec Kit is an open-source toolkit for spec-driven development that installs skills for Copilot by default. Birgitta Böckeler describes it as spec-first and found it overkill for mid-sized features. Microsoft's own write-up reports onboarding time falling from two or three weeks to a few days, but the figure is self-reported and uncontrolled, and the same post advises right-sizing adoption. A single bounded Java change needs one page, not a seven-step lifecycle.

## What Can Go Wrong

Criteria that cannot be checked ("should be fast") give the agent nothing to verify. A verification command that does not run gives a false sense of safety, so run it once yourself before handing it over. Stop conditions that nobody reads are decoration; write them as an action ("stop and ask if two attempts fail").
