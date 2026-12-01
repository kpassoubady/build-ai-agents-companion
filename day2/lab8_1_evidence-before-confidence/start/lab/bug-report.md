# Bug Report: November Total Is Too Low

Reported by the household budget owner.

I added a 40.00 transport expense dated 2026-11-01 and a 25.00 food expense dated 2026-11-30. The November total did not include either one. Expenses dated in the middle of the month are counted correctly.

Expected: `monthlyTotal(YearMonth.of(2026, 11))` includes every expense dated from 2026-11-01 to 2026-11-30, both days included.

Where to look: `ExpenseService.monthlyTotal` in `src/main/java/com/example/expensetracker/ExpenseService.java`.
