# Build AI Agents with GitHub Copilot Companion

Student-facing companion repository for the Build AI Agents with GitHub Copilot course. It contains the Day 1 and Day 2 concepts, demos, labs, shared Java sample project, and supporting course resources.

## Tech Stack

- **Language/Runtime:** Java 21
- **Build/Test:** Maven 3 and JUnit 5
- **Supporting tools:** Bash, Python 3, Mermaid CLI, Markdown
- **Editor:** VS Code with GitHub Copilot

The Personal Expense Tracker under `sample-repo/` is plain Java; it does not use Spring Boot.

## Project Structure

| Path | Purpose |
|:---|:---|
| `day1/` | Assistive-to-agentic concepts, demos, and labs |
| `day2/` | Custom agents, coordination, governance, communication, and capstone |
| `sample-repo/` | Shared Java 21 Personal Expense Tracker baseline |
| `resources/` | Course PDFs and other learner-facing assets |
| `scripts/` | Diagram, slide, Excalidraw, and content export helpers |
| `llm-context/` | LLM planning and course-maintenance context |
| `.agents/`, `.claude/`, `.devin/` | Installed shared skills and scripts |

## Key Commands

| Task | Command |
|:---|:---|
| Verify the course setup | `bash day1/demos/00-verify-setup.sh` |
| Build and test the sample project | `cd sample-repo && mvn -q test` |
| Run a demo/lab check | `bash <demo-or-lab-path>/check.sh` |
| Build Marp slide assets | `./scripts/build-slides.sh -p <slide-path>` |
| Build Mermaid diagrams | `./scripts/build-diagrams.sh [day-folder] [--svg|--png|--both]` |

## Conventions

- Course material is organized under `day1/` and `day2/` with `concepts/`, `demos/`, and `lab*/` sections.
- Runnable lab folders use `start/` for the learner work and `solution/` for the reference implementation.
- Lab and demo verification is performed by repository scripts rather than unverified manual claims.
- Markdown style is governed by `.markdownlint.json`.
- The sample application targets Java 21 and Maven; preserve JUnit 5 test conventions.

## Related Repositories

| Repo | Purpose |
|:---|:---|
| [build-ai-agents](https://github.com/kpassoubady/build-ai-agents) | Primary course repository |
| [build-ai-agents-setup](https://github.com/kpassoubady/build-ai-agents-setup) | Pre-class environment setup and verification |
