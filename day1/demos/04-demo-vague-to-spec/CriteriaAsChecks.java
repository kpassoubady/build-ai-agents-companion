/**
 * Demo - Numbered Criteria Become Runnable Checks
 * Day 1 - Session 4
 *
 * Goal: Show that each numbered acceptance criterion of the monthly-totals specification maps to one executable check.
 *
 * The class below is a small reference implementation of the feature the instructor
 * specifies live in the demo. Each criterion from spec-target.md runs as a check
 * against that implementation with a realistic set of expenses. Use it at the end of
 * the demo, after the live specification is written, to show what "testable" means.
 * It is standalone and does not touch the sample repository.
 *
 * No API key needed. Needs JDK 21 or newer.
 *
 * Run: java day1/demos/04-demo-vague-to-spec/CriteriaAsChecks.java
 */
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CriteriaAsChecks {

    record Expense(String description, BigDecimal amount, LocalDate date) { }

    // Sample data: the same month in two years, a gap month, and a decimal total.
    static final List<Expense> EXPENSES = List.of(
            new Expense("Rent", new BigDecimal("1200.00"), LocalDate.of(2025, 3, 1)),
            new Expense("Groceries", new BigDecimal("84.20"), LocalDate.of(2025, 3, 14)),
            new Expense("Conference ticket", new BigDecimal("350.00"), LocalDate.of(2026, 3, 9)),
            new Expense("Bus pass", new BigDecimal("40.00"), LocalDate.of(2026, 5, 2)));

    /** The behavior under specification: one total per calendar month, earliest first. */
    static Map<YearMonth, BigDecimal> totalByMonth(List<Expense> expenses) {
        Map<YearMonth, BigDecimal> totals = new TreeMap<>();
        for (Expense expense : expenses) {
            totals.merge(YearMonth.from(expense.date()), expense.amount(), BigDecimal::add);
        }
        return totals;
    }

    static int failures = 0;

    static void check(int criterion, String statement, boolean holds) {
        System.out.printf("%-5s criterion %d: %s%n", holds ? "PASS" : "FAIL", criterion, statement);
        if (!holds) {
            failures++;
        }
    }

    static void runCriteria() {
        List<Expense> before = new ArrayList<>(EXPENSES);
        Map<YearMonth, BigDecimal> totals = totalByMonth(EXPENSES);
        System.out.println("totalByMonth result: " + totals);

        check(1, "returns one entry per calendar month that has expenses", totals.size() == 3);
        check(2, "each total is the sum of that month's amounts",
                new BigDecimal("1284.20").equals(totals.get(YearMonth.of(2025, 3))));
        check(3, "March 2025 and March 2026 are separate entries",
                totals.containsKey(YearMonth.of(2025, 3)) && totals.containsKey(YearMonth.of(2026, 3)));
        check(4, "months with no expenses are absent", !totals.containsKey(YearMonth.of(2026, 4)));
        check(5, "entries are ordered earliest month first",
                new ArrayList<>(totals.keySet()).equals(
                        List.of(YearMonth.of(2025, 3), YearMonth.of(2026, 3), YearMonth.of(2026, 5))));
        check(6, "the input expenses are unchanged after the call", before.equals(EXPENSES));
    }

    public static void main(String[] args) {
        System.out.println("--- Specification target: six numbered criteria, six checks ---");
        runCriteria();
        System.out.println();
        System.out.println(failures == 0
                ? "Takeaway: every numbered criterion became one check, so a plan or a patch can be scored per number."
                : "Takeaway: " + failures + " criterion check(s) failed.");
        if (failures > 0) {
            System.exit(1);
        }
    }
}
