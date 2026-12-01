# Welcome and Setup Reference

Checklist and troubleshooting reference for confirming your environment before Session 1 of Build AI Agents with GitHub Copilot.

---

## What You Need

The course uses one Java 21 sample project built with Maven and JUnit 5, edited in VS Code with GitHub Copilot. You need JDK 21, Maven, VS Code with the Extension Pack for Java, a GitHub account on a paid Copilot plan or the Student plan, and access to Microsoft Copilot with your work or school account. The Free plan does not include the cloud agent, which Day 1 uses for delegation, so a Free account will stop you partway through the day.

## Setup Checks

Run these in a terminal, then open the sample project folder in VS Code (the folder, not a single file) and run the build.

```bash
java -version
mvn -version
mvn -q test
```

Both version commands must report Java 21. The Extension Pack for Java accepts Java 1.8 or above, so it will not warn you about a wrong JDK. A quiet `mvn -q test` with no errors means the build and tests passed.

Then open Copilot Chat, send one short prompt, and open the Copilot status dashboard in the VS Code status bar to note your credit balance. Usage draws on GitHub AI Credits, so a balance that runs out stops chat mid-lab.

## Fixes for Java and Maven

| **Symptom** | **Likely cause** | **Fix** |
| :--- | :--- | :--- |
| No IntelliSense or language errors | A single file was opened | Open the project folder |
| Java extensions missing | Pack not installed | Install the Extension Pack for Java |
| `mvn -version` and `java -version` disagree | `JAVA_HOME` points to another JDK | Point `JAVA_HOME` to JDK 21 |
| Compiler or release errors | Runtime older than 21 | Install JDK 21 and rerun |

## Fixes for Copilot and Policy

| **Symptom** | **Likely cause** | **Fix** |
| :--- | :--- | :--- |
| Copilot unavailable after sign-in | Auth problem | Sign out from the Accounts icon, reload the window, sign in again |
| Chat reports no plan | Wrong GitHub account | Sign in with the account that holds the plan |
| Agent mode greyed out | Organization policy | Run Developer: Policy Diagnostics and ask your administrator |
| All AI features disabled | Account not in an approved organization | Sign in with the approved organization account |
| Microsoft Copilot turned off | Tenant policy | Ask your administrator |

## Fixes for Network

If Copilot cannot connect behind a proxy, use an `http://` proxy URL, because `https://` proxy URLs are not supported. For certificate errors caused by SSL inspection, install the custom certificate authority in the operating system trust store and leave certificate validation on. To test a firewall, open `https://api.githubcopilot.com/_ping` and `https://copilot-proxy.githubusercontent.com/_ping`. Microsoft Copilot needs the `*.cloud.microsoft` domain allowed.

## Harness Note

The VS Code Local harness is deprecated and will be removed in February 2027. Copilot is the default harness, and the course uses it throughout.
