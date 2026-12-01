/**
 * Demo - A Green Run Says Nothing About an Unwritten Criterion
 * Day 1 - Session 4
 *
 * Goal: Show that checks derived only from a specification that omits the year criterion pass for an implementation that merges March 2025 with March 2026.
 *
 * Two small illustrative implementations of monthly totals are run against the
 * same expenses. The "month only" implementation is what a plan written without the
 * year criterion can legitimately produce. The checks for the incomplete specification
 * all pass for both; the extra check from the complete specification fails only for
 * the month-only version. This is an illustration written by the course authors, not
 * Copilot output. The live part of the demo shows what Copilot actually plans.
 *
 * No API key needed. Needs JDK 21 or newer.
 *
 * Run: java day1/demos/04-demo-missing-criterion/MissingCriterionCheck.java
 */
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

public class MissingCriterionCheck {

    record Expense(String description, BigDecimal amount, LocalDate date) { }

    record Check(int criterion, String statement, boolean inIncompleteSpec) { }

    static final List<Expense> EXPENSES = List.of(
            new Expense("Rent", new BigDecimal("1200.00"), LocalDate.of(2025, 3, 1)),
            new Expense("Conference ticket", new BigDecimal("350.00"), LocalDate.of(2026, 3, 9)),
            new Expense("Bus pass", new BigDecimal("40.00"), LocalDate.of(2026, 5, 2)));

    static final List<Check> CHECKS = List.of(
            new Check(1, "grand total of the entries equals the sum of all expenses", true),
            new Check(2, "months with no expenses are absent (no zero entries)", true),
            new Check(3, "the input expenses are unchanged after the call", true),
            new Check(4, "March 2025 and March 2026 are separate entries", false));

    static final BigDecimal EXPECTED_SUM = new BigDecimal("1590.00");

    /** Plan without the year criterion: groups by month name only. */
    static Map<?, BigDecimal> monthOnly(List<Expense> expenses) {
        Map<Month, BigDecimal> totals = new EnumMap<>(Month.class);
        for (Expense expense : expenses) {
            totals.merge(expense.date().getMonth(), expense.amount(), BigDecimal::add);
        }
        return totals;
    }

    /** Plan with the year criterion: groups by year and month. */
    static Map<?, BigDecimal> yearMonth(List<Expense> expenses) {
        Map<YearMonth, BigDecimal> totals = new TreeMap<>();
        for (Expense expense : expenses) {
            totals.merge(YearMonth.from(expense.date()), expense.amount(), BigDecimal::add);
        }
        return totals;
    }

    static boolean holds(Check check, Function<List<Expense>, Map<?, BigDecimal>> implementation) {
        List<Expense> before = new ArrayList<>(EXPENSES);
        Map<?, BigDecimal> totals = implementation.apply(EXPENSES);
        return switch (check.criterion()) {
            case 1 -> totals.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add).equals(EXPECTED_SUM);
            case 2 -> totals.values().stream().allMatch(value -> value.signum() > 0);
            case 3 -> before.equals(EXPENSES);
            default -> totals.size() == 3;
        };
    }

    static void report(String name, Function<List<Expense>, Map<?, BigDecimal>> implementation) {
        System.out.println("--- " + name + " ---");
        int incompleteFailures = 0;
        int completeFailures = 0;
        for (Check check : CHECKS) {
            boolean ok = holds(check, implementation);
            String scope = check.inIncompleteSpec() ? "written in both specs" : "only in the complete spec";
            System.out.printf("%-5s criterion %d (%s): %s%n", ok ? "PASS" : "FAIL", check.criterion(), scope, check.statement());
            if (!ok) {
                completeFailures++;
                if (check.inIncompleteSpec()) {
                    incompleteFailures++;
                }
            }
        }
        System.out.println("Run of the incomplete spec's criteria: " + (incompleteFailures == 0 ? "GREEN" : "RED"));
        System.out.println("Run of the complete spec's criteria:   " + (completeFailures == 0 ? "GREEN" : "RED"));
        System.out.println();
    }

    public static void main(String[] args) {
        report("Implementation A: month name only (plan from the incomplete spec)", MissingCriterionCheck::monthOnly);
        report("Implementation B: year and month (plan from the complete spec)", MissingCriterionCheck::yearMonth);
        System.out.println("Takeaway: a green run only covers what was written down; criterion 4 has to be in the specification to be scored or tested.");
    }
}
