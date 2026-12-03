# Build AI Agents with GitHub Copilot

**Duration**: 2 days, 8 hours per day

**Audience**: Engineers, Java developers, technical managers, and development leads moving toward autonomous agentic workflows and standardized AI context engineering.

**Track**: Intermediate agentic software development with GitHub Copilot, VS Code, Java, GitHub, and Microsoft Copilot.

**Prerequisites**:

- Intermediate Java programming skills
- Familiarity with GitHub, Git workflows, and VS Code
- A GitHub Copilot-enabled account
- Access to Microsoft Copilot

## Course Overview

Participants move from assistive coding to governed agentic development. They first examine agent capabilities, delegation boundaries, and verification practices in VS Code. They then prepare repositories with durable instructions and guardrails, write task specifications and agent-ready GitHub issues, and delegate bounded work to the GitHub Copilot cloud agent (the coding agent). On the second day, participants create specialized custom agents, establish review and continuous integration controls, use Microsoft Copilot for selected Outlook and Teams workflows, and record the decisions and evidence needed to deliver a change safely. Throughout both days, the course reuses proven material from Copilot advanced course materials: the Agent Mode and Edit Mode decision table, the repository's working instruction and custom agent files, the pull request template, the CI/CD reference, the `github-copilot-helper` templates and hook scripts, and the `agent-hub` story, specification, and validation contracts.

## Main Topics Covered

- Agent mode, multi-step delegation, and human-agent collaboration
- Repository-specific instructions with `.github/copilot-instructions.md`
- Durable context and guardrails with `AGENTS.md`
- Prompting patterns as verifiable task specifications
- Agent-ready GitHub issues and appropriate delegation boundaries
- GitHub Copilot cloud agent pull request workflows
- Specialized custom agents in VS Code
- Verification-first development, code review, and continuous integration governance
- Microsoft Copilot workflows in Outlook and Teams
- Intentional cross-tool orchestration and long-term maintainability

## Learning Outcomes

By the end of the course, participants will be able to:

- Use GitHub Copilot in VS Code with advanced capabilities, including agent mode and multi-step task delegation.
- Design agent-ready repositories using repository-specific custom instructions to standardize AI behavior across teams.
- Shape GitHub issues and tasks so they can be safely and effectively executed by autonomous coding agents.
- Create and use custom agents in VS Code to act as specialized teammates.
- Apply prompting patterns as task specifications in agentic workflows.
- Integrate Microsoft Copilot selectively into developer workflows using Outlook and Teams.
- Engineer durable context artifacts that improve agent reliability and reduce prompt sprawl.
- Apply agent governance practices, including CI enforcement, code review strategies, and verification-first workflows.
- Combine multiple AI tools intentionally to improve code quality, delivery velocity, and long-term maintainability without over-automation.

## Project Context / Tools

The course uses one shared, non-sensitive Java 21 sample repository built with Maven and JUnit 5. It adapts the Personal Expense Tracker domain from the Copilot advanced course materials as plain Java, and is extended with seeded GitHub issues, a pull request template, and a GitHub Actions workflow. Spring Boot is not required; the instructor introduces it only where a lab cannot be taught in plain Java. Participants need JDK 21, Maven, VS Code with GitHub Copilot, and a GitHub account; setup steps are in the pre-class setup guide distributed before class. Participants work in VS Code with GitHub Copilot Chat and agent mode in the Copilot harness, edit `.github/copilot-instructions.md`, `AGENTS.md`, and `.github/agents/*.agent.md`, use GitHub to delegate issues and inspect pull requests, and run the repository's existing build and test commands. Selected exercises use Microsoft Copilot with prepared Outlook email threads and Teams meeting transcripts. Reference material from `github-copilot-helper` and `agent-hub` serves as source templates and instructor case studies, converted to current Copilot file locations before use. Every lab begins from an independent repository snapshot or supplied artifact and produces a standalone result.

## Day 1: From Coding Assistance to Delegated Development

### Welcome, Course Intro and Setup

**Concept & Demo:** Introduce the instructor, the two-day arc, and the sample repository. Participants confirm JDK 21, Maven, VS Code, Copilot sign-in, and Microsoft Copilot access by building the sample project and sending one prompt in Copilot Chat. The instructor clears setup failures before Session 1 begins.

### 1. From Assistive AI to Agentic Development

**Concept & Demo:** Compare inline suggestions, inline chat, Ask, Plan, and agent mode with a mode ladder adapted from the Agent Mode versus Edit Mode decision table in the Copilot advanced materials. Edit mode is deprecated in VS Code 1.126 (it remains only for users whose organization disables agent mode by policy), so it appears as a note for learners who meet older material. Run one bounded multi-step Java change in agent mode and review the plan and diff step by step. Name the three delegation types (agent-only, human-only, collaborative) and the verification each one requires.

### 2. Agent-Ready Repositories with Copilot Instructions

**Concept & Demo:** Show how repository structure, discoverable build commands, and `.github/copilot-instructions.md` change what Copilot produces. Start with a weak instruction file, submit a plain Java change, and show the wrong test style in the output. Add one architecture rule, repeat the same request, and show the output following the rule. Walk through the Java starter in `github-copilot-helper`, adapted to plain Java 21 where it assumes Spring Boot.

**Labs 1.1 and 2.1: Delegation Boundary Map and Instruction Behavior Test:** Participants start from a fresh Java 21 repository snapshot.
- Part A: Classify ten supplied development tasks as agent-only, human-only, or collaborative. Delegate one safe maintenance task in agent mode, approve the plan, and write a delegation record that names each point where they approved or changed a step.
- Part B: Create `.github/copilot-instructions.md` with two rules of their own, such as a test naming convention and a no-new-dependencies rule. Send the same bounded request before and after adding the rules, and save both diffs with a one-paragraph comparison.

Outcome: a delegation record and an instruction file that measurably changed agent output.

### 3. Durable Context and Guardrails with AGENTS.md

**Concept & Demo:** Explain why chat prompts and issue text are not durable context, and where `AGENTS.md` sits relative to `.github/copilot-instructions.md`. Build an `AGENTS.md` for the sample repository with layout, build and test commands, boundaries, and verification steps. Confirm the file was discovered in the Customizations editor (Chat: Open Customizations) and in the response's References section, then ask Copilot to plan a supplied task and check that the plan uses the build command. These checks show discovery and behavior, not guaranteed compliance. Show that Copilot combines both files without ranking them, so contradictions must be deleted.

**Breakout Lab 3.1: Context Contract:** Participants start with a standalone repository brief and a broken `AGENTS.md` that contains a transient task, a contradiction with the instructions file, and a missing build command. They write a corrected `AGENTS.md`, delete the transient and contradictory lines, and verify it by asking Copilot to plan a supplied task and checking that the plan uses the correct build command. Outcome: a context contract under one page.

### 4. Prompting Patterns as Task Specifications

**Concept & Demo:** Break a vague request into a task specification with a goal, constraints, numbered acceptance criteria, verification commands, and stop conditions. Rewrite one vague feature request live, then show how a missing acceptance criterion produces a plan that skips it. Note that prompt files are a legacy Local harness feature, so reusable specifications are kept as repository documents or skills.

**Breakout Lab 4.1: Specification Repair:** Participants receive a vague request for a small Java feature in a fresh repository snapshot. They write a task specification with numbered acceptance criteria and a verification command, ask Copilot agent mode for a plan, and score the plan against each criterion. They revise the specification once where the plan misses a criterion. Outcome: a reusable specification file and its scored plan.

### 5. Designing Work and Issues for Agents

**Concept & Demo:** Decompose a broad feature into slices with bounded scope, explicit dependencies, testable outcomes, and a recovery path. Show an issue rejected for untestable acceptance criteria and explain the fix. Decide for each slice whether it stays agent-only, human-only, or collaborative.

**Breakout Lab 5.1: Issue Refactoring Clinic:** Participants take a poorly scoped issue from the sample repository and write an agent-ready replacement using the supplied template. They list assumptions, name the files the agent may change, write three testable acceptance criteria with a command for each, and add non-goals. They check the issue against an agent success checklist. Outcome: a standalone issue ready to assign.

### Day 1 Session Breakdown Table

| Session | Duration |
| :--- | ---: |
| Welcome, Course Intro & Setup | 20 min |
| 1. From Assistive AI to Agentic Development (Concept & Demo) | 30 min |
| 2. Agent-Ready Repositories with Copilot Instructions (Concept & Demo) | 40 min |
| Labs 1.1 and 2.1: Delegation Boundary Map and Instruction Behavior Test | 40 min |
| Morning Break | 15 min |
| Kahoot Quiz 1 | 15 min |
| 3. Durable Context and Guardrails with AGENTS.md (Concept & Demo) | 40 min |
| Lab 3.1: Context Contract | 40 min |
| Lunch | 45 min |
| 4. Prompting Patterns as Task Specifications (Concept & Demo) | 30 min |
| Lab 4.1: Specification Repair | 40 min |
| Afternoon Break | 15 min |
| Kahoot Quiz 2 | 15 min |
| 5. Designing Work and Issues for Agents (Concept & Demo) | 40 min |
| Lab 5.1: Issue Refactoring Clinic | 40 min |
| Day 1 Wrap and Q & A | 15 min |
| **Total** | **8 hours** |

## Day 2: Specialized Agents, Governance, and Cross-Tool Workflows

### 6. Creating Specialized Custom Agents in VS Code

**Concept & Demo:** Create `.github/agents/java-test-reviewer.agent.md` live, covering the description, tools, instructions, and boundaries. Show the tool aliases current in the Copilot harness and explain why a narrow tool set matters. Run the same review task with the custom agent and the default agent, and compare the two outputs.

### 7. Coordinating Custom Agents without Losing Control

**Concept & Demo:** Separate planning, implementation, and review across agents, and pass work between them through a durable artifact rather than copied chat history. Use the `agent-hub` factory chain and its three human checkpoints as the instructor case study. Show where the developer inspects evidence and approves each transition.

**Labs 6.1 and 7.1: Specialist Teammate and Controlled Agent Handoff:** Participants start from a fresh repository snapshot.
- Part A: Create a custom agent for one bounded role (test reviewer, refactoring planner, or documentation verifier). Test it on two supplied tasks, and record each place where it stays inside its boundary and each place where it does not.
- Part B: Create a planner agent from the same template and use it to write a plan file. Hand that file to a supplied reviewer agent definition, and record the context preserved, the context lost, and the human decision required.

Outcome: an agent definition, a capability report, and a handoff record.

### 8. Verification and Governance for Agent Changes

**Concept & Demo:** Require evidence before merge. Contrast an instruction that asks for tests with a GitHub Actions job that fails the pull request when tests fail. State that agent hooks are a preview feature and that GitHub Actions is the authoritative merge gate.

**Lab 8.1: Evidence Before Confidence and Governance Gate Design:** Participants start from an isolated Java bug and an incomplete workflow file in a fresh repository snapshot.
- Part A: Write a failing JUnit test that captures the expected behavior, run it to confirm the failure, and direct Copilot to repair the implementation with a retry limit of two. Rerun the full suite and inspect the diff for unrelated changes.
- Part B: Add a Maven test job and a required review rule to the workflow, define escalation for changes outside an allowed path list, and decide whether the agent-generated change can merge.

Outcome: a verification log, a working workflow file, and a governance matrix with a justified merge decision.

### 9. Microsoft Copilot for Developer Communication Workflows

**Concept & Demo:** Use Microsoft Copilot in Outlook and Teams on prepared content. Demonstrate an incident email thread summary and a Teams meeting recap, and show the license and transcription settings each one needs. Stress source boundaries: every claim must trace to the supplied text, and sensitive details stay out of the output.

**Breakout Lab 9.1: Communication-to-Context Pipeline:** Participants use a self-contained incident email thread or Teams transcript to produce a source-grounded summary with decisions, owners, and open questions. They check each claim against the source and sort each detail into an issue, a repository artifact, or nowhere. Outcome: a verified development brief and a context-placement table.

### 10. Governed Cross-Tool Agentic Workflow

**Concept & Demo:** Combine Copilot in VS Code, repository instructions, custom agents, CI evidence, and Microsoft Copilot outputs in one workflow. Extend the tool-selection decision table to cover custom agents and Microsoft Copilot. Demonstrate two decision points: where a second tool improves the result, and where manual work is faster and safer.

**Breakout Lab 10.1: Agentic Delivery Capstone:** Participants receive a fresh Java repository, a communication brief, and a feature request. They write an agent-ready issue, decide which context updates belong in `AGENTS.md` or `.github/copilot-instructions.md`, run one bounded change in agent mode with an approved plan, and apply the verification and CI gates from Session 8 to the result. Outcome: a delivery packet with the issue, context decision, evidence, and merge recommendation.

### Day 2 Session Breakdown Table

| Session | Duration |
| :--- | ---: |
| Recap and Questions on Day 1 | 20 min |
| 6. Creating Specialized Custom Agents in VS Code (Concept & Demo) | 30 min |
| 7. Coordinating Custom Agents without Losing Control (Concept & Demo) | 40 min |
| Labs 6.1 and 7.1: Specialist Teammate and Controlled Agent Handoff | 40 min |
| Morning Break | 15 min |
| Kahoot Quiz 3 | 15 min |
| 8. Verification and Governance for Agent Changes (Concept & Demo) | 40 min |
| Lab 8.1: Evidence Before Confidence and Governance Gate Design | 60 min |
| Lunch | 45 min |
| 9. Microsoft Copilot for Developer Communication Workflows (Concept & Demo) | 30 min |
| Lab 9.1: Communication-to-Context Pipeline | 30 min |
| Afternoon Break | 15 min |
| Kahoot Quiz 4 | 15 min |
| 10. Governed Cross-Tool Agentic Workflow (Concept & Demo) | 30 min |
| Lab 10.1: Agentic Delivery Capstone | 40 min |
| Wrap up and Q & A | 15 min |
| **Total** | **8 hours** |

## Teaching Philosophy

Instruction treats agent output as a proposal that must earn trust through evidence. Demonstrations make context, delegation boundaries, tool choices, and verification steps visible. Each lab is modular, begins with independent materials, and ends with a usable artifact that learners can inspect without relying on work completed earlier in the course.

## Documentation Currency

Reviewed against Visual Studio Code, GitHub, and Microsoft documentation on 2026-11-30. These tools change often; the instructor should verify file locations, tool names, and feature behavior against current documentation before each delivery. Java 21 is pinned by the client and is not updated. Spring Boot is not pinned, and the course does not depend on it.

- [Visual Studio Code Docs: Understand agent customization](https://code.visualstudio.com/docs/agents/concepts/customization)
- [Visual Studio Code Docs: Custom agent file reference](https://code.visualstudio.com/docs/agents/reference/custom-agent-file-reference)
- [Visual Studio Code Docs: Custom instructions reference](https://code.visualstudio.com/docs/agents/reference/custom-instructions-reference)
- [GitHub Docs: Kick off a task with Copilot agents on GitHub](https://docs.github.com/en/copilot/how-tos/copilot-on-github/use-copilot-agents/kick-off-a-task)
- [Microsoft Support: Summarize an email thread with Copilot in Outlook](https://support.microsoft.com/en-us/outlook/copilot-pages/summarize-an-email-thread-with-copilot-in-outlook)
- [Microsoft Support: Recap a Teams meeting](https://support.microsoft.com/en-us/topic/recap-a-teams-meeting-2e62a761-5dd8-4315-8100-5b41bb2c8a41)
