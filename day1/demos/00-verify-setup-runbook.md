# Demo 0: Verify Your Setup

Session 0: Welcome, Course Intro and Setup

## Goal

Confirm that JDK 21, Maven, VS Code, your Copilot sign-in and your Copilot plan all work. You do this by building the sample project, running its tests, and sending one prompt in Copilot Chat. Fix any failure now, before Session 1. This takes about 10 minutes.

## What You Need

- The companion repository, `build-ai-agents-companion`, cloned on your machine. Run every command below from its root folder.
- JDK 21 and Maven installed.
- VS Code with GitHub Copilot signed in.
- A Copilot account on a paid plan or the Student plan, with credits remaining.

The sample project is `sample-repo` in the repository root. The script for this demo is `day1/demos/00-verify-setup.sh`. It needs no API key and does not call Copilot.

## Setup

1. Open the `sample-repo` folder in VS Code. Open the folder, not a single file.
2. Make sure you have network access to Maven Central. The first Maven run downloads dependencies from there, so a blocked proxy shows up in this demo.

## Steps

### Step 1: Run the check script

Do: from the repository root, run:

```bash
bash day1/demos/00-verify-setup.sh
```

Expect: Step 1 finds `java` and `mvn` on the PATH.

If your repository folder is not named `build-ai-agents-companion`, pass the sample project path as an argument: `bash day1/demos/00-verify-setup.sh sample-repo`.

You can also skip the script and run the commands yourself. `java -version` and `mvn -version` work from any folder. Run `mvn -q test` inside `sample-repo`:

```bash
java -version
mvn -version
cd sample-repo && mvn -q test
```

### Step 2: Check the JDK versions

Do: read the Step 2 lines the script prints.

Expect: `java -version` and Maven both report Java 21. The script compares the two, because a mismatch means Maven is using a different JDK than your shell does. Setting `JAVA_HOME` to the JDK 21 path is the usual fix. This is practical advice, not documented behavior.

### Step 3: Build and test

Do: read the Step 3 and Step 4 output.

Expect: `mvn -q test` exits with 0, and the surefire line shows 6 tests run and 0 failures.

### Step 4: Send one prompt in Copilot Chat

Do: in VS Code, with the `sample-repo` folder open, open Copilot Chat and send:

```text
List the classes in com.example.expensetracker and name the test class for ExpenseService.
```

Expect: the answer names the five main classes and `ExpenseServiceTest`.

### Step 5: Check your credit balance

Do: open the Copilot status dashboard in the VS Code status bar.

Expect: a credit balance is visible.

This matters because agent mode and the cloud agent draw on monthly AI credits, and a Pro pool can run out during a lab-heavy day. On the Free plan you can use agent mode in VS Code, but you have no cloud agent, which Session 5 uses.

## Takeaway

Run the script until it prints this line, then confirm that your Copilot prompt and credit balance worked:

```text
Takeaway: Java 21, Maven, and the JUnit 5 tests all ran here, so the build side of your setup is ready.
```

## Troubleshooting

When the script reports a failure, read the `FAIL` line, then read the evidence line above it.

| Symptom | First action |
| :--- | :--- |
| Script says java or Maven reports 17, 25, or another version | Install or select JDK 21, then rerun `java -version` and `mvn -version` |
| `mvn -q test` cannot download dependencies | Check the proxy, then test that Maven Central is reachable |
| No IntelliSense in VS Code | Open the project folder and install the Extension Pack for Java |
| Copilot unavailable after sign-in | Sign out from the Accounts icon, reload the window, sign in again |
| Chat says no plan | Sign in with the GitHub account that holds the plan |
| Agent mode greyed out | Run Developer: Policy Diagnostics, then ask your administrator |
| Chat blocked behind a proxy or firewall | Use an `http://` proxy URL, and test the two Copilot `_ping` endpoints in a browser |
| Microsoft Copilot turned off | Tenant policy. Ask your administrator, and continue the day |

The full troubleshooting reference is in `day1/concepts/00-welcome-setup.md`. If your fix needs an administrator, you can continue with Session 1 while you wait.
