# Day 1: From Assistive AI to Agentic Development

Day 1 of Build AI Agents with GitHub Copilot. You move from using Copilot as an assistant to delegating bounded work to it, and you learn to give it durable context, precise specifications and well-scoped issues. The running project is the Personal Expense Tracker, a small Java 21 and Maven application.

## Concepts

Reference documents to read before, during and after each session.

| Session | Concept | Topic |
| :--- | :--- | :--- |
| 0 | [Welcome and Setup Reference](concepts/00-welcome-setup.md) | Environment checklist and troubleshooting |
| 1 | [From Assistive AI to Agentic Development](concepts/01-assistive-to-agentic.md) | Copilot surfaces and choosing the right mode |
| 2 | [Agent-Ready Repositories with Copilot Instructions](concepts/02-agent-ready-repositories.md) | Instruction files that change what Copilot produces |
| 3 | [Durable Context and Guardrails with AGENTS.md](concepts/03-agents-md-durable-context.md) | AGENTS.md as a context contract |
| 4 | [Prompting Patterns as Task Specifications](concepts/04-prompting-task-specifications.md) | Goals, constraints, acceptance criteria and verification |
| 5 | [Designing Work and Issues for Agents](concepts/05-designing-work-for-agents.md) | Slicing work and writing issues an agent can finish |

## Demos

Instructor demos you can also run on your own. The [demos index](demos/README.md) lists every demo with setup requirements.

| Demo | Session | Title |
| :--- | :--- | :--- |
| 0 | 0 | [Verify Your Setup](demos/00-verify-setup-runbook.md) ([script](demos/00-verify-setup.sh)) |
| 1.1 | 1 | [Mode Decision Walk-Through](demos/01-mode-decision-walkthrough.md) |
| 1.2 | 1 | [One Bounded Multi-Step Java Change in Agent Mode](demos/01-bounded-change-agent-mode.md) |
| 2.1 | 2 | [Same Request, One Added Rule](demos/02-demo-instruction-effect/RUNBOOK.md) |
| 2.2 | 2 | [A Java 21 Instruction File Walkthrough](demos/02-demo-java-instruction-file/RUNBOOK.md) |
| 3.1 | 3 | [Build an AGENTS.md for the Sample Repository](demos/03-build-agents-md/README.md) |
| 3.2 | 3 | [A Contradiction Between Two Files, Fixed by Deleting](demos/03-conflict-and-fix/README.md) |
| 4.1 | 4 | [Vague Request to Task Specification](demos/04-demo-vague-to-spec/README.md) |
| 4.2 | 4 | [A Missing Criterion and the Plan That Skips It](demos/04-demo-missing-criterion/README.md) |
| 5.1 | 5 | [Decompose a Broad Feature into Agent-Sized Slices](demos/05-decompose-feature-slices/README.md) |
| 5.2 | 5 | [An Issue Rejected for Untestable Criteria, and the Fix](demos/05-reject-untestable-issue/README.md) |

## Labs

Each lab has a `README.md` with the scenario and steps, a `start/` folder to work in, a `solution/` folder to compare against, and a `check.sh` or check tool where noted.

| Lab | Session | Title | Time | Start | Solution |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1.1 and 2.1 | 1, 2 | [Delegation Boundary Map and Instruction Behavior Test](lab1_1_2_1_delegation-boundary-instruction-test/README.md) | 40 min | [start](lab1_1_2_1_delegation-boundary-instruction-test/start/) | [solution](lab1_1_2_1_delegation-boundary-instruction-test/solution/) |
| 3.1 | 3 | [Context Contract](lab3_1_context-contract/README.md) | 40 min | [start](lab3_1_context-contract/start/) | [solution](lab3_1_context-contract/solution/) |
| 4.1 | 4 | [Specification Repair](lab4_1_specification-repair/README.md) | | [start](lab4_1_specification-repair/start/) | [solution](lab4_1_specification-repair/solution/) |
| 5.1 | 5 | [Issue Refactoring Clinic](lab5_1_issue-refactoring-clinic/README.md) | | [start](lab5_1_issue-refactoring-clinic/start/) | [solution](lab5_1_issue-refactoring-clinic/solution/) |

## Requirements

JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. Run [Demo 0](demos/00-verify-setup-runbook.md) first to confirm your environment.
