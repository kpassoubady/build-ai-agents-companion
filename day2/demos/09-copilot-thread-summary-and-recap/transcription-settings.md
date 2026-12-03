# Transcription settings: three layers, one table

A Teams recap exists only if transcription was on. Three settings decide that, and the lowest-numbered layer that blocks wins. If you run live mode, confirm the values for your own account with your Teams administrator. Do not read them from this file.

Sources: `ms-learn-teams-copilot-meetings-2026`, `ms-support-teams-catchup-2026`, `ms-learn-intelligent-recap-2026`, `ms-learn-recap-no-transcript-2026`.

## The three layers

| Layer | Who sets it | Setting | Values and effect |
| :--- | :--- | :--- | :--- |
| 1. Copilot policy | Tenant administrator, Teams meeting policy `-Copilot` | Whether Copilot may run in meetings and what the organizer can choose | `Enabled`: default option is "Only during the meeting" and the organizer may change it. `EnabledWithTranscript`: the default value, "During and after the meeting", enforced, organizers cannot change it. `EnabledWithTranscriptDefaultOn`. `Disabled`. |
| 2. Transcription policy | Tenant administrator, Teams meeting policy `-AllowTranscription` | Whether people may transcribe | With transcription not allowed and the "During and after" option, licensed users cannot use Copilot unless another participant who may transcribe starts it. |
| 3. Organizer option | Meeting organizer, Meeting options | Copilot and transcript behaviour for this meeting | See the next table. |

## What each organizer option keeps

| Organizer option | Behaviour | Transcript kept | Recap tab later |
| :--- | :--- | :--- | :--- |
| During and after the meeting | Transcription is required to use Copilot. Stopping transcription stops Copilot. | Yes | Yes |
| Only during the meeting | Speech-to-text only. Afterwards untranscribed speech and Copilot interactions are no longer available. | No | No |
| Off | Copilot is disabled. Recording and transcription are also disabled. | No | No |

## Other conditions to confirm

| Condition | What Microsoft documents |
| :--- | :--- |
| Recording | Full recap with speakers, topics and chapters needs recording allowed. Without it, recap works without the recording, speakers, topics and chapters. |
| Recap without a transcript | Scheduled meetings only. Toggle in Meeting options before the meeting, or by the organizer, co-organizer or presenter during it. The summary is a Word file in the organizer's OneDrive, kept 120 days by default. Needs a Copilot licence for the organizer and for attendees who view it. |
| Encryption | Not available in end-to-end encrypted meetings. |
| Hosting | Copilot does not work in meetings hosted outside the participant's organisation. |
| Licence | Pages disagree on exact tiers. Read the label shown in the product on your account. Do not state a licence name from memory. |
