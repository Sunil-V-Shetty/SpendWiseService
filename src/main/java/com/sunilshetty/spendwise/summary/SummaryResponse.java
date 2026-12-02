package com.sunilshetty.spendwise.summary;

import java.math.BigDecimal;

public record SummaryResponse(
        String month,
        BigDecimal budget,
        BigDecimal spent,
        BigDecimal remaining,
        int expenseCount) {

    public static SummaryResponse from(String month, MonthlySummary summary) {
        return new SummaryResponse(month, summary.budget(), summary.spent(), summary.remaining(),
                summary.expenseCount());
    }
}
