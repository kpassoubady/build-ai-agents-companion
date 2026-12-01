package com.example.expensetracker;

import java.math.BigDecimal;
import java.util.Map;

/** Renders a plain-text report of spending per category. */
public class ExpenseReport {

    public String render(ExpenseService service) {
        Map<Category, BigDecimal> totals = service.totalByCategory();
        if (totals.isEmpty()) {
            return "No expenses recorded.\n";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Expense report\n");
        sb.append("==============\n");
        BigDecimal grand = BigDecimal.ZERO;
        if (totals.containsKey(Category.FOOD)) {
            BigDecimal t = totals.get(Category.FOOD);
            sb.append("FOOD: ").append(t.toPlainString()).append("\n");
            grand = grand.add(t);
        }
        if (totals.containsKey(Category.TRANSPORT)) {
            BigDecimal t = totals.get(Category.TRANSPORT);
            sb.append("TRANSPORT: ").append(t.toPlainString()).append("\n");
            grand = grand.add(t);
        }
        if (totals.containsKey(Category.HOUSING)) {
            BigDecimal t = totals.get(Category.HOUSING);
            sb.append("HOUSING: ").append(t.toPlainString()).append("\n");
            grand = grand.add(t);
        }
        if (totals.containsKey(Category.ENTERTAINMENT)) {
            BigDecimal t = totals.get(Category.ENTERTAINMENT);
            sb.append("ENTERTAINMENT: ").append(t.toPlainString()).append("\n");
            grand = grand.add(t);
        }
        if (totals.containsKey(Category.OTHER)) {
            BigDecimal t = totals.get(Category.OTHER);
            sb.append("OTHER: ").append(t.toPlainString()).append("\n");
            grand = grand.add(t);
        }
        sb.append("TOTAL: ").append(grand.toPlainString()).append("\n");
        return sb.toString();
    }
}
