# Part A: Classification

> Sample answer for instructors and for checking your work after you try the lab yourself. Your reasons and your diffs will differ.

| Task | Classification | Reason |
| :--- | :--- | :--- |
| T1 | agent-only | Bounded comment-only change with no behavior change, and the existing tests prove nothing broke. |
| T2 | agent-only | One small test with a clear expected result, checked by a single command. |
| T3 | human-only | Authentication and password storage are security decisions with lasting consequences, so I decide and use the agent at most to explain options. |
| T4 | collaborative | The product choice between per-category and per-day views is open, so I plan with the agent, pick a view, then review the diff. |
| T5 | human-only | The change needs knowledge of two repositories the agent cannot see, which is a broad context-rich refactor. |
| T6 | agent-only | A mechanical rename that the compiler and the tests will catch if the agent misses a use. |
| T7 | human-only | Bank account numbers are personal data leaving the system, which needs a privacy and policy decision first. |
| T8 | agent-only | A documentation edit, and I can verify the commands it names by running them. |
| T9 | collaborative | Database choice, schema, and configuration are open, so I review the plan, steer the choices, and stop the agent if it adds unexpected dependencies. |
| T10 | collaborative | The change spans several files and the default and rounding rules are undecided, so I decide them first and then review the agent's implementation. |
