package com.sunilshetty.spendwise.expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(
        UUID id,
        BigDecimal amount,
        ExpenseCategory category,
        LocalDate spentOn,
        String note,
        Instant createdAt) {

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getAmount(), expense.getCategory(),
                expense.getSpentOn(), expense.getNote(), expense.getCreatedAt());
    }
}
