# Day 2: Custom Agents, Governance and Cross-Tool Workflows

Day 2 of Build AI Agents with GitHub Copilot. You build specialized custom agents, coordinate them through durable files, put verification gates around agent changes, use Microsoft Copilot for developer communication, and finish with one governed workflow across tools. The running project is still the Personal Expense Tracker, a Java 21 and Maven application.

## Concepts

Reference documents to read before, during and after each session.

| Session | Concept | Topic |
| :--- | :--- | :--- |
| 6 | [Creating Specialized Custom Agents in VS Code](concepts/06-custom-agents-vscode.md) | Narrow agent files and comparing them with the default agent |
| 7 | [Coordinating Custom Agents without Losing Control](concepts/07-coordinating-custom-agents.md) | Plan, implement and review handoffs through a file |
| 8 | [Verification and Governance for Agent Changes](concepts/08-verification-governance.md) | Instructions versus gates that fail the build |
| 9 | [Microsoft Copilot for Developer Communication Workflows](concepts/09-microsoft-copilot-communication.md) | Summaries and recaps checked against their source |
| 10 | [Governed Cross-Tool Agentic Workflow](concepts/10-governed-cross-tool-workflow.md) | One change across brief, plan, agent mode, read-only agent and CI |

## Demos

Instructor demos you can also run on your own. The [demos index](demos/README.md) lists every demo with setup requirements.

| Demo | Session | Title |
| :--- | :--- | :--- |
| 6 | 6 | [Create a Narrow Java Test Reviewer and Compare It with the Default Agent](demos/06-custom-agent-runbook.md) ([check script](demos/06-check-agent-file.sh)) |
| 7 | 7 | [Plan, Implement, Review with a Durable File](demos/07-plan-implement-review-handoff/README.md) |
| 8 | 8 | [An Instruction Asks for Tests, a Gate Fails the Pull Request](demos/08-instruction-vs-gate/README.md) |
| 9 | 9 | [Summarise an Incident Thread, Recap a Meeting, Check the Source](demos/09-copilot-thread-summary-and-recap/README.md) |
| 10 | 10 | [One Governed Workflow Across Tools, With Two Decision Points](demos/10-governed-cross-tool-workflow.md) ([verify script](demos/10-verify-demo.sh)) |

## Labs

Each lab has a `README.md` with the scenario and steps, a `start/` folder to work in, and a `solution/` folder to compare against. Labs with a `check.sh` can verify your work from the command line.

| Lab | Session | Title | Time | Start | Solution |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 6.1 and 7.1 | 6, 7 | [Specialist Teammate and Controlled Agent Handoff](lab6_1_7_1_specialist-teammate-and-agent-handoff/README.md) | 40 min | [start](lab6_1_7_1_specialist-teammate-and-agent-handoff/start/) | [solution](lab6_1_7_1_specialist-teammate-and-agent-handoff/solution/) |
| 8.1 | 8 | [Evidence Before Confidence and Governance Gate Design](lab8_1_evidence-before-confidence/README.md) | 60 min | [start](lab8_1_evidence-before-confidence/start/) | [solution](lab8_1_evidence-before-confidence/solution/) |
| 9.1 | 9 | [Communication-to-Context Pipeline](lab9_1_communication-to-context-pipeline/README.md) | 30 min | [start](lab9_1_communication-to-context-pipeline/start/) | [solution](lab9_1_communication-to-context-pipeline/solution/) |
| 10.1 | 10 | [Agentic Delivery Capstone](lab10_1_agentic-delivery-capstone/README.md) | 40 min | [start](lab10_1_agentic-delivery-capstone/start/) | [solution](lab10_1_agentic-delivery-capstone/solution/) |

## Requirements

JDK 21, Maven, Git, and VS Code with GitHub Copilot signed in. Demo 9 can also run in prepared mode without Microsoft Copilot access. Day 1 is in [../day1/README.md](../day1/README.md).
