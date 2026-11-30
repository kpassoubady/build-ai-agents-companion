# Durable Context and Guardrails with AGENTS.md

Reference for what belongs in an AGENTS.md file, how VS Code Copilot loads it next to `.github/copilot-instructions.md`, and how to check the result.

---

## Why Chat and Issue Text Are Not Durable

A chat prompt or issue description reaches the agent once, for one task, and is gone in the next session. A repository file that is always on is included with each request, so every session starts with the same facts. Durable context is the set of project facts that stay true across tasks: where the code lives, which commands build and test it, and what is off limits.

## What AGENTS.md Is

AGENTS.md is an open, plain Markdown format described as a README for agents. It has no required schema. The format site lists common sections such as overview, build and test commands, code style, and security considerations. GitHub's analysis of more than 2,500 files found that the effective ones name executable commands early, show real examples, and state boundaries, and that vague files fail most often.

## Loading and Precedence

In the VS Code Copilot harness, applicable user and repository instructions are combined and the documentation defines no general precedence order between files. If the two files name different build commands, both reach the model and the outcome is unpredictable. Other surfaces differ, as the table shows. The safe rule everywhere is the same: each rule lives in exactly one file, and contradictions are deleted.

| Surface | Documented behavior |
| :--- | :--- |
| **VS Code, Copilot harness** | Applicable files are combined, with no general precedence order |
| **Copilot Chat on GitHub.com** | Personal, then repository, then organization instructions take precedence in that order |
| **GitHub Docs and agents.md** | The nearest AGENTS.md takes precedence |

Nested AGENTS.md files are experimental in the Copilot harness, and a single Maven module needs only a root file. The Local harness is deprecated and will be removed in February 2027.

## A Minimal Contract

A short file covers layout, commands, conventions, boundaries, and what done means.

```markdown
# AGENTS.md
## Commands
- Build and test: `mvn -q test`
## Boundaries
- Do not add dependencies to pom.xml without approval.
## Done means
- `mvn -q test` passes and the change is summarized in one line.
```

OpenAI reported keeping its AGENTS.md near 100 lines as a table of contents into a docs directory (the vendor's own account of one project).

## Verifying That It Loaded

Open the Chat: Open Customizations editor and confirm the file appears under Instructions. Then check the References section of a response, where it is available. Both checks confirm inclusion, not compliance. A model's own description of its workflow is not a documented way to confirm loading. To test behavior, ask Copilot to plan a supplied task and check that the plan uses the file's build command.

## What the Evidence Says

Two 2026 preprints differ in what they measure. Gloaguen and colleagues found that context files do not generally improve task success, raise inference cost by over 20% on average, and that repository overviews did not help. Lulla and colleagues found AGENTS.md associated with a 28.64% lower median runtime and 16.58% fewer output tokens, with comparable completion. Neither shows that AGENTS.md improves correctness. Include what an agent cannot discover, keep the file short, and measure the effect.

## What Can Go Wrong

A pasted task such as "fix issue 42" goes stale yet is sent with every request. A rule repeated in two files invites contradiction. Instructions guide the model but do not enforce behavior, so rules that must hold belong in tests, CI, and review.
