package com.sunilshetty.spendwise.summary;

import com.sunilshetty.spendwise.budget.BudgetService;
import com.sunilshetty.spendwise.expense.ExpenseService;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SummaryService {

    private final BudgetService budgets;
    private final ExpenseService expenses;
    private final MonthlySummaryCalculator calculator;

    public SummaryService(BudgetService budgets, ExpenseService expenses, MonthlySummaryCalculator calculator) {
        this.budgets = budgets;
        this.expenses = expenses;
        this.calculator = calculator;
    }

    @Transactional(readOnly = true)
    public SummaryResponse get(UUID ownerId, YearMonth month) {
        MonthlySummary summary = calculator.calculate(budgets.amount(ownerId, month), expenses.amounts(ownerId, month));
        return SummaryResponse.from(month.toString(), summary);
    }
}
