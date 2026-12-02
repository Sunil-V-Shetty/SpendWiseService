package com.sunilshetty.spendwise.summary;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MonthlySummaryCalculator {

    public MonthlySummary calculate(BigDecimal budget, List<BigDecimal> expenseAmounts) {
        BigDecimal effectiveBudget = budget == null ? BigDecimal.ZERO : budget;
        BigDecimal spent = expenseAmounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MonthlySummary(
                effectiveBudget,
                spent,
                effectiveBudget.subtract(spent),
                expenseAmounts.size());
    }
}
