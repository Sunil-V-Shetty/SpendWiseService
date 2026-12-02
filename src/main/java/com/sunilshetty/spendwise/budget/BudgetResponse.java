package com.sunilshetty.spendwise.budget;

import java.math.BigDecimal;
import java.time.Instant;

public record BudgetResponse(String month, BigDecimal amount, Instant updatedAt) {

    public static BudgetResponse from(MonthlyBudget budget) {
        return new BudgetResponse(budget.getMonthKey(), budget.getAmount(), budget.getUpdatedAt());
    }
}
