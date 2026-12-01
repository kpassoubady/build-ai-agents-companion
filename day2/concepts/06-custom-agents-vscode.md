# Creating Specialized Custom Agents in VS Code

Reference for the custom agent file in VS Code, the four parts worth teaching, and why a narrow tool list is the real boundary.

---

## What a Custom Agent Is

A custom agent is a saved role for work you repeat, with its own instructions, its own tools, and its own output format. VS Code documents it as the right fit for a recurring role, and it also says you do not need a custom agent for every task. Built-in agents, repository custom instructions, and skills come first. Reach for a custom agent when the same kind of job keeps returning and you keep re-typing the same rules, such as reviewing the quality of JUnit tests.

## The File and Where It Lives

A custom agent is one Markdown file with YAML frontmatter, saved as `.agent.md` under `.github/agents` in the workspace. User-level agents sit under `~/.copilot/agents`. The older `.chatmode.md` files were renamed to custom agents in VS Code 1.106, so convert them rather than copy them. You can create the file from Chat with the Open Customizations view or the Chat: New Custom Agent command. The same file also works for the Copilot cloud agent from Session 5, though a few fields are ignored on GitHub.com.

## The Four Parts

The file has more fields than a first agent needs. Teach four.

| **Part** | **Where** | **Job** |
| :--- | :--- | :--- |
| **description** | Frontmatter, required | Tells people and the model when to pick this agent |
| **tools** | Frontmatter | Lists what the agent can do at all |
| **Instructions** | Body | Task, checks, and the output format |
| **Boundaries** | Body | Scope, stopping point, and what it never does |

Body instructions are added after your repository custom instructions and win if they conflict, so shared conventions still belong in AGENTS.md rather than in every agent.

## Tool Aliases

In the Copilot harness the tool aliases are `execute`, `read`, `edit`, `search`, `agent`, `web`, and `todo`, and `*` means all tools. If you omit `tools`, the agent gets all of them. Unknown names are ignored without an error, so a typo does not fail. Check the tool activity in the chat to see what the agent really used. Do not copy tool names such as `fetch` or `terminal` from older posts or training pages.

## Why a Narrow Tool Set Matters

A sentence such as "do not edit files" in the body is guidance, and VS Code says plainly that instructions guide the model but do not guarantee compliance. A tool list is the permission boundary. A reviewer that only reads code does not need `edit`, `execute`, or `agent`. The demo gives the same review task to the default agent and to a reviewer with `tools: [read, search]`, then compares what each one touched. It is one run, so it shows the mechanism and proves nothing about quality in general.

## Boundaries That Hold

Write boundaries the way you write a task specification. Give a defined input, a stopping point, and an output with a file and line for every finding. Name what the agent never does, and add a rule only when a failure recurs, then test it again. A reviewer that needs to run `mvn test` is a different, wider agent and deserves its own name.

## What Can Go Wrong

A vague description such as "helps with tests" gives the model no reason to choose the agent. A prose-only boundary on an agent with all tools fails silently. Fields from older sources, such as `handoffs`, `agents`, `argument-hint`, and `infer`, belong to the Local harness or are deprecated, and the Local harness is being removed in February 2027. Leave them out. Session 7 passes work between agents through a named file instead.
