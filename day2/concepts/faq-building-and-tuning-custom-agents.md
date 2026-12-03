# FAQ: Building and Tuning Custom Agents with GitHub Copilot

## Question

I want to build my own custom AI agent and work with it in GitHub Copilot, and I want to learn how to tune it. Does this course cover that?

## Answer

Yes for building an agent and working with it in Copilot, and partly for tuning it. Session 6 teaches you to create a custom agent file and check how it behaves. Session 7 teaches you to chain agents through a file. Tuning is a short exercise on top of that, not a session of its own.

### What the course covers

| Piece | Where | What you do |
|:---|:---|:---|
| Concept | [06-custom-agents-vscode.md](06-custom-agents-vscode.md) | Learn the `.agent.md` file under `.github/agents`, the four parts (description, tools, instructions, boundaries), the tool aliases, and why the `tools` list is the real boundary rather than prose. |
| Demo 6 | [06-custom-agent-runbook.md](../demos/06-custom-agent-runbook.md) | Create `java-test-reviewer` from the Chat UI, run the same review prompt on the default agent and on the custom one, and compare tool activity, files changed, and findings against 8 seeded defects (D1 to D8). You also probe the boundary with "Fix the tests", and an optional step removes the `tools:` line. Helpers are `06-check-agent-file.sh` and a reference agent file. |
| Lab 6.1 and 7.1 | [lab6_1_7_1_specialist-teammate-and-agent-handoff](../lab6_1_7_1_specialist-teammate-and-agent-handoff/README.md) | Pick a role, write your own agent from `agent-template.md`, and run two supplied tasks that deliberately push against its boundary. Record where it held in `capability-report.md`. Then build a `lab-planner`, hand its plan file to a supplied `plan-reviewer` in a fresh session, and record what survived in `handoff-record.md`. |
| Demo 7 and concept 7 | [07-plan-implement-review-handoff](../demos/07-plan-implement-review-handoff), [07-coordinating-custom-agents.md](07-coordinating-custom-agents.md) | Cover coordination and handoff between agents. |

### Where tuning fits

Tuning here means improving an agent's instructions and boundaries after you see it misbehave, and checking that the change helped.

- Concept 6 gives the rule: add a rule only when a failure recurs, then test it again.
- Part C of Lab 6.1 turns that into an exercise. Take one place where your agent stepped outside its boundary, add one rule, run the same task twice before and twice after, and write a verdict in `reports/tuning-record.md`. It is an optional stretch outside the 40-minute lab block.
- Demo 6 compares two agents but does not include a tune-and-rerun loop.

Model output varies between runs. A handful of runs shows a direction, not proof that a change worked, so the record asks you to say what the runs can and cannot show.

### What the course does not cover

- **Agents that edit code.** The lab roles are read-only reviewers and planners. The planner gets `edit` for one plan file only.
- **Model and advanced file fields.** Concept 6 leaves out `model`, `handoffs`, `agents`, and `argument-hint` on purpose. The Local harness that supports some of them is being removed, so the course uses the Copilot harness.
- **Systematic evaluation.** There is no test set or scoring harness for comparing versions of an agent.
- **Agents outside Copilot.** Building agents with an SDK or another framework is out of scope. The course stays in Copilot in VS Code.
