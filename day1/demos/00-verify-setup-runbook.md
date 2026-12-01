# Instructor Runbook: Verify Your Setup

Day 1, Welcome, Course Intro and Setup. Demo scheduled in a 20 minute session. Plan 8 to 10 minutes for the demo and fixes.

## Goal

Every learner confirms JDK 21, Maven, VS Code, Copilot sign-in, and plan by building the sample project, running its tests, and sending one prompt in Copilot Chat. You clear failures before Session 1.

## Before Class

1. Confirm the sample repository exists at `build-ai-agents-companion/sample-repo` and `mvn -q test` passes on your machine under JDK 21.
2. Run `bash day1/demos/00-verify-setup.sh` once on the classroom network. The first Maven run downloads dependencies from Maven Central, so a blocked proxy shows up here.
3. Check that your own Copilot account is on a paid plan or the Student plan, and open the Copilot status dashboard to see that credits remain.
4. Open the live GitHub plans page and confirm the plan names and the cloud agent row still match the Plans and the Cloud Agent slide.
5. Keep the sample repository folder open in VS Code, not a single file.

## Run Sequence

| Step | Action | Expected result |
| :--- | :--- | :--- |
| 1 | From the primary repo root run `bash day1/demos/00-verify-setup.sh` | Step 1 finds `java` and `mvn` on the PATH |
| 2 | Read the Step 2 lines aloud | `java -version` and Maven both report Java 21 |
| 3 | Watch Step 3 and Step 4 | `mvn -q test` exits 0 and the surefire line shows 6 tests, 0 failures |
| 4 | In VS Code open Copilot Chat and send: `List the classes in com.example.expensetracker and name the test class for ExpenseService.` | The answer names the five main classes and `ExpenseServiceTest` |
| 5 | Open the Copilot status dashboard in the status bar | A credit balance is visible |

Learners run the same commands in their own terminals (`java -version`, `mvn -version`, `mvn -q test`) and send the same prompt. They do not need the script.

## What to Say

Frame the check with the research: agent mode and the cloud agent draw on monthly AI credits, and a Pro pool can run out during a lab-heavy day. A learner on the Free plan can use agent mode in VS Code but has no cloud agent, which Session 5 uses. Say this before anyone is surprised.

When the script reports a failure, read the FAIL line, then read the evidence line above it. The script compares the Java version that `java -version` reports with the one Maven reports. A mismatch means Maven is using a different JDK than the shell does. Setting `JAVA_HOME` to the JDK 21 path is the usual fix. This guidance comes from instructor experience and is not backed by a cited source, so do not present it as documented behavior.

## Failure Handling

| Symptom | First action |
| :--- | :--- |
| Script says java or Maven reports 17, 25, or another version | Install or select JDK 21, then rerun `java -version` and `mvn -version` |
| `mvn -q test` cannot download dependencies | Check the proxy, then test that Maven Central is reachable |
| No IntelliSense in VS Code | Open the project folder and install the Extension Pack for Java |
| Copilot unavailable after sign-in | Sign out from the Accounts icon, reload the window, sign in again |
| Chat says no plan | Sign in with the GitHub account that holds the plan |
| Agent mode greyed out | Run Developer: Policy Diagnostics, then ask the learner's administrator |
| Chat blocked behind a proxy or firewall | Use an `http://` proxy URL, and test the two Copilot `_ping` endpoints in a browser |
| Microsoft Copilot turned off | Tenant policy. Ask the learner's administrator, and continue the day |

The companion concept doc for this session holds the full troubleshooting reference. Pair learners whose fix needs an administrator with a neighbor, and continue with Session 1.

## Closing Line

Run the script until the Takeaway line reports that the build side is ready, then confirm the prompt and credit balance by a show of hands.
