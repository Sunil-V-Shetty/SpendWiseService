package com.sunilshetty.spendwise.summary;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class MonthlySummaryCalculatorTest {

    private final MonthlySummaryCalculator calculator = new MonthlySummaryCalculator();

    @Test
    void calculatesBudgetSpentAndRemainingForMonth() {
        MonthlySummary summary = calculator.calculate(
                new BigDecimal("1000.00"),
                List.of(new BigDecimal("125.40"), new BigDecimal("74.60")));

        assertThat(summary.budget()).isEqualByComparingTo("1000.00");
        assertThat(summary.spent()).isEqualByComparingTo("200.00");
        assertThat(summary.remaining()).isEqualByComparingTo("800.00");
        assertThat(summary.expenseCount()).isEqualTo(2);
    }

    @Test
    void reportsNegativeRemainingWhenSpendingExceedsBudget() {
        MonthlySummary summary = calculator.calculate(
                new BigDecimal("100.00"), List.of(new BigDecimal("125.00")));

        assertThat(summary.remaining()).isEqualByComparingTo("-25.00");
    }

    @Test
    void treatsMissingBudgetAsZeroForEmptyMonth() {
        MonthlySummary summary = calculator.calculate(null, List.of());

        assertThat(summary.budget()).isEqualByComparingTo("0.00");
        assertThat(summary.spent()).isEqualByComparingTo("0.00");
        assertThat(summary.remaining()).isEqualByComparingTo("0.00");
        assertThat(summary.expenseCount()).isZero();
    }
}
