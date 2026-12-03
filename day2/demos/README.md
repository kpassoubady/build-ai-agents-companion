# Day 2 Demos

Hands-on demos for Day 2. Each row gives the demo name, the session it belongs to, what you will do, and where to find it. You can do every demo on your own by following its guide.

| # | Demo | Session | What you will do | Folder / File |
| :--- | :--- | :--- | :--- | :--- |
| 6 | Create a Narrow Java Test Reviewer and Compare It with the Default Agent | Session 6: Creating Specialized Custom Agents in VS Code | Create `.github/agents/java-test-reviewer.agent.md`, run one review task with the custom agent and with the default agent, and compare tool activity, files changed and report shape. | [06-custom-agent-runbook.md](06-custom-agent-runbook.md) (uses [06-custom-agent-fixture/](06-custom-agent-fixture/), [06-custom-agent-reference/](06-custom-agent-reference/) and [06-check-agent-file.sh](06-check-agent-file.sh)) |
| 7 | Plan, Implement, Review with a Durable File | Session 7: Coordinating Custom Agents without Losing Control | Hand work from a planner to an implementer to a reviewer through one plan file, and check the evidence and the decision at each transition. | [07-plan-implement-review-handoff/](07-plan-implement-review-handoff/) |
| 8 | An Instruction Asks for Tests, a Gate Fails the Pull Request | Session 8: Verification and Governance for Agent Changes | Show that an instruction file cannot stop a broken change, while the command a CI job runs fails on it. | [08-instruction-vs-gate/](08-instruction-vs-gate/) |
| 9 | Summarise an Incident Thread, Recap a Meeting, Check the Source | Session 9: Microsoft Copilot for Developer Communication Workflows | Summarise a prepared incident thread and meeting, then trace every claim in each summary to a line of the source and flag claims and sensitive terms that do not belong in an issue. | [09-copilot-thread-summary-and-recap/](09-copilot-thread-summary-and-recap/) |
| 10 | One Governed Workflow Across Tools, With Two Decision Points | Session 10: Governed Cross-Tool Agentic Workflow | Walk one small change through a brief, repository instructions, a plan file, VS Code agent mode, a read-only custom agent and a CI step, and decide twice whether a second tool or doing it by hand is better. | [10-governed-cross-tool-workflow.md](10-governed-cross-tool-workflow.md) (uses [10-governed-workflow-fixture/](10-governed-workflow-fixture/), [10-governed-workflow-patches/](10-governed-workflow-patches/) and [10-verify-demo.sh](10-verify-demo.sh)) |

## Running a Demo

Each demo has its own guide with setup, numbered steps and what you should see. Run commands from the root of this repository (`build-ai-agents-companion`) unless the guide says otherwise.

Common requirements: JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. Demo 9 can also run in prepared mode without Microsoft Copilot access.
