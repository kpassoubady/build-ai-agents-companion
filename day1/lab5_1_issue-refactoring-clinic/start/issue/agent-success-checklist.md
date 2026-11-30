# Agent success checklist

Use this list on your finished issue. Items marked (tool) are checked by `tools/CheckIssue.java`. Items marked (you) need your judgment.

## Is the issue complete?

- [ ] (tool) The title is a descriptive phrase of at least four words with no placeholder left in it.
- [ ] (tool) Problem, Assumptions, Allowed files, Acceptance criteria and Non-goals sections are all present.
- [ ] (tool) Every instruction is visible text. No HTML comment appears anywhere, because the agent does not receive HTML comments.
- [ ] (you) Everything the agent needs is in the issue body. Comments added after assignment are not seen by the agent.

## Is the work bounded?

- [ ] (tool) Each file in Allowed files exists, is named exactly, and is not a wildcard or a folder.
- [ ] (you) The change fits one branch and one pull request. If it needs two, split it into two issues.
- [ ] (you) A teammate could tell, from the Non-goals, what the agent must leave alone.

## Can you verify the result?

- [ ] (tool) There are exactly three numbered acceptance criteria.
- [ ] (tool) Each criterion has a Command line that starts with mvn, ./mvnw or java.
- [ ] (tool) No criterion uses a vague word such as better, faster, properly or user friendly.
- [ ] (tool, with --run) Every command runs on the unmodified repository. A red result because the new tests do not exist yet is expected. A broken command is not.
- [ ] (you) A failing command would tell you which criterion was missed.
