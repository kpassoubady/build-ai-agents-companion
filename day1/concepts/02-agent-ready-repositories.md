# Agent-Ready Repositories with Copilot Instructions

Reference for repository instruction files in VS Code, what separates a weak file from an effective one, and how to test whether a rule changed Copilot's output.

---

## What an Instruction File Does

An instruction file is plain Markdown that Copilot sends with every request in the repository. Because it travels with every message, it competes with your prompt for context. The repository-wide file is `.github/copilot-instructions.md`. Path-specific files live under `.github/instructions/` as `NAME.instructions.md` and use an `applyTo` glob in their frontmatter. `AGENTS.md` can sit at the root or in subfolders.

## Who Reads Which File

| Surface | Repository-wide | Path-specific | AGENTS.md |
| :--- | :--- | :--- | :--- |
| **VS Code chat** | Yes | Yes | Yes |
| **VS Code code review** | Yes | No | No |
| **GitHub.com chat** | Yes | No | No |

Put any rule you cannot afford to lose in the repository-wide file.

## Combination Without Ranking

VS Code combines every applicable file and defines no general order between them. If two files disagree, you cannot predict the winner, so delete the contradiction. This is VS Code behavior. GitHub.com chat does rank personal, repository, and organization instructions, and GitHub gives the nearest `AGENTS.md` precedence.

## Weak and Effective Rules

A weak rule tells Copilot what it already knows. An effective rule states a local fact the code does not settle, or a command you have run yourself.

| Weak | Effective |
| :--- | :--- |
| Write clean, well-tested Java | Tests use JUnit 5 and are named `shouldDoXWhenY` |
| Follow best practices | Build and test with `mvn -q test` |
| Use modern Java | Java 21 only, records for value objects, no preview features |
| Do not break anything | Do not add dependencies to `pom.xml` |

Keep only commands you have validated, and remove advice a compiler or formatter already enforces. These rows are the course's own examples, checked against the sample repository, and no external source backs them.

## The Evidence Is Mixed

Gloaguen et al. (2026) found that context files did not generally improve task success and raised inference cost by more than 20 percent. LLM-generated files lowered resolution slightly, and developer-written files showed a small gain that was not statistically significant. Their benchmarks are not Copilot-specific. The practical reading is to write few rules, write them by hand, and add one only after you have seen the failure it prevents.

## Testing a Rule

Run a bounded request and save the diff. Add one rule, repeat the identical request, and save the second diff. Compare file names, test names, and imports, and note any dependency change. Copilot may not follow instructions identically every time, so repeat the run when the result surprises you. To troubleshoot a file, disable it temporarily and rerun.

## What Can Go Wrong

Vague rules change nothing visible. Two files that contradict each other produce unpredictable output in VS Code. A rule copied from another project can name a command that does not exist here, and Copilot will repeat it with confidence.
