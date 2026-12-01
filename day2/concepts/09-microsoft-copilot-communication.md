# Microsoft Copilot for Developer Communication Workflows

Reference for using Microsoft Copilot in Outlook and Teams to summarise incident communication, checking the result against its source, and deciding where each detail belongs.

---

## Two Tools, One Habit

Microsoft Copilot can summarise an Outlook email thread and recap a Teams meeting. Both produce text that reads well and sounds certain. Microsoft's own application card warns that in summarising content Copilot may include information that is not present in its input sources, and that its mistakes may be hard to detect. The habit this session teaches is simple: nothing from a summary reaches an issue or a repository until a person has found it in the supplied text.

## Which Licence Do You Have

Microsoft Learn describes three tiers: Copilot Chat (Basic), Microsoft 365 Copilot (Basic), and Microsoft 365 Copilot (Premium, the add-on). The product is now called Microsoft Copilot. Microsoft pages disagree on whether the Outlook thread summary needs the add-on, and Teams intelligent recap lists a Teams Premium or Microsoft Copilot licence as a prerequisite. This course does not hard-code a licence statement. Read the label in the product on the account you are using, and ask your administrator when it is unclear. The lab runs without any licence.

## Transcription Has Three Layers

A Teams recap exists only if transcription was on, and three settings decide that. The administrator sets a Copilot meeting policy, the default value of which is enforced and cannot be changed by organisers. A separate transcription policy controls who may transcribe. The organiser then picks During and after the meeting, Only during the meeting, or Off. Only the first keeps a transcript for later questions. Off disables Copilot, recording and transcription together. Full recap with speakers, topics and chapters also needs recording to be allowed. Intelligent recap can also run without saving a transcript for scheduled meetings, producing a Word file in the organiser's OneDrive. Copilot does not work in end-to-end encrypted meetings.

## The Source Boundary Is a Human Step

Sensitivity labels and Purview data loss prevention control what Copilot may read. Content that grants view but not extract rights is not summarised, and Outlook features are not supported on signed or encrypted emails. No fetched Microsoft page says Copilot removes sensitive details from what it writes. A summary can repeat a hostname, a customer name or a credential that was in the source. Labels on Teams meetings and chats are not currently recognised by Copilot, so an unlabelled summary does not prove an unlabelled source. The person who copies the summary is the filter.

## Citations Are Pointers

Outlook thread summaries on Windows, web and Mac may include numbered citations that link to emails in the thread. Teams answers cite the sources used. Treat a citation as the place to look, not as proof. The check itself is manual: split the summary into single claims, find the supporting line in the source, and mark each claim supported, partly supported or not found.

## Placing Details

Each verified detail has one of three homes. Course convention, not Microsoft guidance, suggests the following split.

| Destination | What belongs there | Examples |
| :--- | :--- | :--- |
| **Issue** | Confirmed decisions, acceptance criteria, reproduction steps | Reproduction steps, agreed fix scope |
| **Repository artifact** | Stable conventions that outlast the incident | A rule for AGENTS.md or a runbook line |
| **Nowhere** | Names, customer details, credentials, hostnames, internal URLs, personal data, speculation, unverified claims | A pasted token, a private hostname |

Anything pasted into an issue becomes visible to everyone with access to the repository, so the default for doubtful content is nowhere.

## What Can Go Wrong

Summaries omit content, and answers differ between runs, so a missing item is not evidence that it was never said. Open questions are often flattened into decisions. Owners and dates are the details most likely to cause rework when wrong, so check those first.
