# Development brief: INC-2431

## Problem

- Expenses dated on the last day of a month are left out of the month-end report, because ReportService builds the range with date.isBefore(endDate). [L18-20] (C1)

## Decisions

- Make the end date inclusive in ReportService. [L30] (C3)
- Write the failing boundary test before changing ReportService, with cases for 31 Oct and 29 Feb 2028. [L38-39] (C6) (C7)
- Thursday 05 Nov is the target for the fix. It is a target, not a promise. [L54] (C8)

## Owners

- Marcus owns the fix. [L30] (C13)
- Aisha reviews the tests. [L31] (C5)
- Aisha drafts the AGENTS.md rule on report date ranges after the fix merges. [L56-57] (C14)

## Open questions

- Do we regenerate past months for every customer, and who checks the weekly report? [L55-56] (C11)
- The weekly report may have the same bug. Marcus has not looked at it. [L22-23] (C9)
