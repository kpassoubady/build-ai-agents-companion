# Day 1 Demos

Hands-on demos for Day 1. Each row gives the demo name, the session it belongs to, what you will learn from it, and where to find it. You can do every demo on your own by following its guide.

| # | Demo | Session | What you will do | Folder / File |
| :--- | :--- | :--- | :--- | :--- |
| 0 | Verify Your Setup | Session 0: Welcome, Course Intro and Setup | Confirm JDK 21, Maven, VS Code and Copilot sign-in by building the sample project, running its tests, and sending one prompt in Copilot Chat. | [00-verify-setup.sh](00-verify-setup.sh), [00-verify-setup-runbook.md](00-verify-setup-runbook.md) |
| 1.1 | Mode Decision Walk-Through | Session 1: From Assistive AI to Agentic Development | Show that each Copilot surface (inline chat, Ask, Plan, Agent) fits a different request, and that the working tree proves what each one did. | [01-mode-decision-walkthrough.md](01-mode-decision-walkthrough.md) (uses [01-bounded-change-fixture/](01-bounded-change-fixture/)) |
| 1.2 | One Bounded Multi-Step Java Change in Agent Mode | Session 1: From Assistive AI to Agentic Development | Show a plan reviewed before code, each tool call approved at Manual permission, and a diff and test run verified independently of the agent's report. | [01-bounded-change-agent-mode.md](01-bounded-change-agent-mode.md) (uses [01-bounded-change-fixture/](01-bounded-change-fixture/)) |
| 2.1 | Same Request, One Added Rule | Session 2: Agent-Ready Repositories with Copilot Instructions | Show that one added instruction rule changes the diff Copilot produces for an identical request, measured from the Git diff and a Maven build. | [02-demo-instruction-effect/](02-demo-instruction-effect/) |
| 2.2 | A Java 21 Instruction File Walkthrough | Session 2: Agent-Ready Repositories with Copilot Instructions | Turn generic Java guidance into a short Java 21 and Maven instruction file, and prove every command and name in it exists in the repository. Offline. | [02-demo-java-instruction-file/](02-demo-java-instruction-file/) |
| 3.1 | Build an AGENTS.md for the Sample Repository | Session 3: Durable Context and Guardrails with AGENTS.md | Build an AGENTS.md with layout, commands, boundaries and verification steps, test its claims against the repository, and check discovery in VS Code. | [03-build-agents-md/](03-build-agents-md/) |
| 3.2 | A Contradiction Between Two Files, Fixed by Deleting | Session 3: Durable Context and Guardrails with AGENTS.md | Show that AGENTS.md and `.github/copilot-instructions.md` are combined without a precedence order, so a contradiction must be removed by deleting one side. | [03-conflict-and-fix/](03-conflict-and-fix/) |
| 4.1 | Vague Request to Task Specification | Session 4: Prompting Patterns as Task Specifications | Rewrite one vague feature request into a task specification live, and show a numbered criterion becoming a runnable check. | [04-demo-vague-to-spec/](04-demo-vague-to-spec/) |
| 4.2 | A Missing Criterion and the Plan That Skips It | Session 4: Prompting Patterns as Task Specifications | Compare the plan from a specification that omits the year criterion with the plan from the complete specification, scored per criterion. | [04-demo-missing-criterion/](04-demo-missing-criterion/) |
| 5.1 | Decompose a Broad Feature into Agent-Sized Slices | Session 5: Designing Work and Issues for Agents | Show why a broad request fails as one agent task, then slice it with bounded scope, dependencies, testable outcomes and recovery paths. | [05-decompose-feature-slices/](05-decompose-feature-slices/) |
| 5.2 | An Issue Rejected for Untestable Criteria, and the Fix | Session 5: Designing Work and Issues for Agents | Run the same check on a vague issue and its rewrite, read the rejection reasons, and see that the accepted issue's commands start red. | [05-reject-untestable-issue/](05-reject-untestable-issue/) |

## Running a Demo

Each demo has its own guide (`README.md`, `RUNBOOK.md` or a `.md` file next to the demo) with setup, numbered steps and what you should see. Run commands from the root of this repository (`build-ai-agents-companion`) unless the guide says otherwise.

Common requirements: JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. Demo 2.2 needs no Copilot call.
