# From Assistive AI to Agentic Development

Reference for assistive versus agentic Copilot use in VS Code, the built-in modes, delegation types, and the verification each needs.

---

## Assistive Versus Agentic

An assistive tool responds to one request with one response, and you decide what to do with it. An agent uses a language model and tools to complete a goal on your behalf. It works in a loop of understanding (finding and reading code), acting (editing code and tests), and validating (running checks). When a check fails, it diagnoses the result, makes another change, and validates again. You describe the goal, the constraints, and how to verify success, then review what changed.

## Modes in VS Code

The older ladder of completion, chat, edit mode, and agent mode is out of date. Edit mode was deprecated in VS Code 1.110 and its hiding setting was removed in 1.126. The current built-in agents are Ask, Plan, and Agent, with inline suggestions and inline chat beside them. The Local harness is deprecated and will be removed in February 2027, so start sessions with the Copilot harness.

| Surface | What it does | Use it when |
| :--- | :--- | :--- |
| **Inline suggestions** | Completes the next code or next edit as you type | You know what to write and want speed |
| **Inline chat** | Makes a focused edit on selected code | The change is small, local, and known |
| **Ask** | Answers questions about the codebase without changing files | You need to understand code first |
| **Plan** | Researches the task and proposes steps for review | The approach is uncertain or the change spans parts |
| **Agent** | Edits files, runs commands, and validates the result | The task is multi-step and has a way to check it |

## Plan, Then Implement

For a complex task, use `/plan` so the agent proposes implementation steps, relevant files, and verification steps before any code changes. Review the plan for scope, project fit, and a verification step you can run, then choose Implement Plan. Skip planning for a small, well-defined edit.

## Permission Levels

The Copilot harness offers Manual, Assisted, and Allow all approval levels. Manual is the default. Allow all skips ordinary confirmations, including for destructive actions, so use Manual while you learn what the agent does.

## Three Delegation Types

The labels agent-only, human-only, and collaborative are this course's own framing, not a published standard. They draw on GitHub guidance about tasks that suit an agent and tasks to keep for yourself.

| Type | Typical work | Verification |
| :--- | :--- | :--- |
| **Agent-only** | Bug fixes, test coverage, documentation, technical debt | Review the diff and run the tests yourself |
| **Collaborative** | Uncertain or multi-part changes | Review the plan, steer or stop mid-run, then review the diff |
| **Human-only** | Security, personal data, authentication, broad cross-repository refactors | You do the work; use the agent at most to explain |

## Verification Is Not Optional

An agent's report that a task is complete is not proof that it meets your requirements. Before you keep a change, inspect the diff, run the tests, and confirm that only expected files changed. In this course's Java repository, that means `mvn -q test` passes, JUnit 5 tests cover the changed behavior, and no dependency was added without review.

## What Can Go Wrong

Evidence on productivity is mixed. A 2023 experiment found one task completed faster with an early Copilot, while a 2025 study of experienced developers found tasks took longer, and METR's 2026 follow-up calls its own setup unreliable. Treat any speed claim as specific to its task, tool, and date.
