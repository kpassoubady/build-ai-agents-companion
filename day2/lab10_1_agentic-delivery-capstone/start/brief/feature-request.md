# Feature request: monthly budget check

From: Priya Nair (product). Source for context: `source-transcript.txt` and the recap. Where the two disagree, the transcript wins.

Add this method to `ExpenseService`:

```java
public Map<Category, BigDecimal> overBudget(YearMonth month, Map<Category, BigDecimal> limits)
```

It returns, for the given month, each category whose total spending is over its limit, mapped to the amount over (spent minus limit). Categories with no limit are ignored. The method does not store limits, send anything, or change `ExpenseRepository`.

Deliver it as one small change with tests.
