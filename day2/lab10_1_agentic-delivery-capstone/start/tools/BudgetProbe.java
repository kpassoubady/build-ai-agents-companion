import com.example.expensetracker.Category;
import com.example.expensetracker.Expense;
import com.example.expensetracker.ExpenseRepository;
import com.example.expensetracker.ExpenseService;
import com.example.expensetracker.InMemoryExpenseRepository;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Lab 10.1 independent probe. It checks the budget-check behavior from outside the agent's own tests.
 * It is a course-authored check, not a GitHub or Copilot feature.
 *
 * Run from the project root after compiling:
 *   mvn -q compile
 *   java -cp target/classes tools/BudgetProbe.java
 */
public class BudgetProbe {

    private static int checks = 0;
    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        Method method = findMethod();
        check("overBudget(YearMonth, Map) exists and returns a Map", method != null,
                "add public Map<Category, BigDecimal> overBudget(YearMonth, Map<Category, BigDecimal>) to ExpenseService");
        if (method == null) {
            finish();
            return;
        }

        ExpenseService service = new ExpenseService(new InMemoryExpenseRepository());
        service.add(expense("Groceries", "120.00", Category.FOOD, 2026, 3, 1));
        service.add(expense("Dinner", "80.00", Category.FOOD, 2026, 3, 31));
        service.add(expense("Last month food", "500.00", Category.FOOD, 2026, 2, 28));
        service.add(expense("Next month food", "500.00", Category.FOOD, 2026, 4, 1));
        service.add(expense("Bus pass", "50.00", Category.TRANSPORT, 2026, 3, 10));
        service.add(expense("Cinema", "60.00", Category.ENTERTAINMENT, 2026, 3, 12));
        service.add(expense("Rent", "900.00", Category.HOUSING, 2026, 4, 1));

        Map<Category, BigDecimal> limits = new EnumMap<>(Category.class);
        limits.put(Category.FOOD, new BigDecimal("150"));
        limits.put(Category.TRANSPORT, new BigDecimal("50"));
        limits.put(Category.HOUSING, new BigDecimal("100"));

        Map<?, ?> result = (Map<?, ?>) method.invoke(service, YearMonth.of(2026, 3), limits);

        check("over-limit category maps to the overage; first and last day count, other months do not",
                result.get(Category.FOOD) instanceof BigDecimal over && over.compareTo(new BigDecimal("50")) == 0,
                "FOOD should map to 50 (200.00 on 2026-03-01 and 2026-03-31, limit 150); the 500.00 expenses on 2026-02-28 and 2026-04-01 must not count");
        check("spending exactly at the limit is not over (50.00 spent, limit 50, different scale)",
                !result.containsKey(Category.TRANSPORT),
                "compare with compareTo, not equals, and use a strict greater-than");
        check("a category with no limit is ignored", !result.containsKey(Category.ENTERTAINMENT),
                "ENTERTAINMENT has no limit and must not appear");
        check("an expense in another month does not count (HOUSING spent only in April)",
                !result.containsKey(Category.HOUSING), "HOUSING must not appear for March");
        check("only the one over-budget category is returned", result.size() == 1,
                "expected 1 entry, got " + result.size());

        Map<?, ?> empty = (Map<?, ?>) method.invoke(service, YearMonth.of(2025, 1), limits);
        check("a month with no expenses returns an empty map", empty.isEmpty(), "got " + empty);

        List<String> repoMethods = Arrays.stream(ExpenseRepository.class.getDeclaredMethods())
                .map(Method::getName).sorted().toList();
        check("ExpenseRepository still declares only findAll and save",
                new TreeSet<>(repoMethods).equals(new TreeSet<>(List.of("findAll", "save"))),
                "found " + repoMethods);

        check("totalByCategory still works",
                service.totalByCategory().get(Category.TRANSPORT).compareTo(new BigDecimal("50")) == 0,
                "existing behavior changed");
        finish();
    }

    private static Method findMethod() {
        try {
            Method m = ExpenseService.class.getMethod("overBudget", YearMonth.class, Map.class);
            return Map.class.isAssignableFrom(m.getReturnType()) ? m : null;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Expense expense(String description, String amount, Category category, int y, int m, int d) {
        return new Expense(description, new BigDecimal(amount), category, LocalDate.of(y, m, d));
    }

    private static void check(String name, boolean ok, String hint) {
        checks++;
        if (ok) {
            System.out.println("PASS  " + name);
        } else {
            failures++;
            System.out.println("FAIL  " + name);
            System.out.println("      " + hint);
        }
    }

    private static void finish() {
        if (failures == 0) {
            System.out.println("RESULT: PASS (" + checks + " checks)");
        } else {
            System.out.println("RESULT: FAIL (" + failures + " of " + checks + " checks failed)");
            System.exit(1);
        }
    }
}
