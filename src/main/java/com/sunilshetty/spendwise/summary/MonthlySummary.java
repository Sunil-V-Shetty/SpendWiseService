package com.sunilshetty.spendwise.summary;

import java.math.BigDecimal;

public record MonthlySummary(
        BigDecimal budget,
        BigDecimal spent,
        BigDecimal remaining,
        int expenseCount) {
}
