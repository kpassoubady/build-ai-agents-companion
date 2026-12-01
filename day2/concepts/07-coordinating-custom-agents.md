# Coordinating Custom Agents without Losing Control

Reference for splitting planning, implementation, and review across custom agents, passing work through a durable file, and keeping a human decision at every transition.

---

## Separate Work by Role

A custom agent earns its place when a recurring role needs its own instructions and its own tools. Planning needs to read and write one document. Implementation needs to edit code and run tests. Review needs to read only. A separate agent per role keeps the reviewer from fixing what it should report. More agents are not always better. Published evidence is mixed, and sequential work gains little from extra agents, so keep the chain short.

## Pass a File, Not the Chat

A fresh session or a subagent does not see the conversation that produced a plan. A compacted chat is a summary of the history, which loses detail without telling you what it lost. A file written deliberately by the planner is a better handoff. The VS Code Plan agent gives no stable file location, so this course chooses the path, for example `docs/plans/report-refactor-plan.md`, and names it in both the planner's instructions and the next prompt.

## What the Plan File Carries

| Section | What the next agent needs it for |
| :--- | :--- |
| **Goal** | One sentence to judge every later step against |
| **Acceptance criteria** | Observable outcomes, each with a command |
| **Files to change** | The boundary a reviewer checks the diff against |
| **Out of scope** | Work the reviewer should not ask for |
| **Decisions** | Choices made in chat that the file must now state |
| **Open questions** | Must be empty before approval |

Anything the planner knew but did not write down is lost at the handoff. The reviewer then guesses.

## Boundaries Come from Tools

A sentence such as "do not edit files" in an agent's instructions guides the model but does not enforce anything. The tools list does. A reviewer that declares only `read` and `search` cannot edit or run commands. The planner needs `edit` to write its file, and `edit` cannot be limited to one path, so you verify afterwards that only the plan file changed. In the Copilot harness the `handoffs` and `agents` frontmatter fields are not accepted; they work only in the deprecated Local harness. The handoff is the file plus your action of opening the next session and naming it.

## Human Checkpoints

Each transition needs evidence you inspect and a decision you make. Before implementation, you check that the plan has numbered criteria with commands and no open questions. Before review, you check that the tests failed first and passed after, and that only planned files changed. Before a pull request, you check that every finding cites the plan. Approving a plan and approving tool actions are separate decisions in VS Code.

## The agent-hub Pattern

The instructor's agent-hub repository runs seven agents in a chain. Each writes a numbered file, such as `02-story.md` and `03-spec.md`, and the next agent reads it. At the default supervised level there are three human checkpoints: the story, the technical brief, and the hand-off summary before the pull request. Between build, verify, and validate, mechanical gates apply instead of a person. Its own retrospective of 18 runs found that most artifact volume restated earlier artifacts and that one 465-line brief was approved in 56 minutes. That is one author's data, but it shows why checkpoint files must be short and checkable.

## What Can Go Wrong

The usual failures are decisions left in chat, an approval given without reading, and an agent whose instructions say read-only while its tools do not. Check the file, check the tools, and read before you approve.
