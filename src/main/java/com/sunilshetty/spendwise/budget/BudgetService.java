package com.sunilshetty.spendwise.budget;

import com.sunilshetty.spendwise.core.ResourceNotFoundException;
import com.sunilshetty.spendwise.user.AppUser;
import com.sunilshetty.spendwise.user.AppUserRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BudgetService {

    private final MonthlyBudgetRepository budgets;
    private final AppUserRepository users;

    public BudgetService(MonthlyBudgetRepository budgets, AppUserRepository users) {
        this.budgets = budgets;
        this.users = users;
    }

    @Transactional
    public BudgetResponse set(UUID ownerId, YearMonth month, BudgetRequest request) {
        String monthKey = month.toString();
        MonthlyBudget budget = budgets.findByOwner_IdAndMonthKey(ownerId, monthKey)
                .map(existing -> {
                    existing.updateAmount(request.amount());
                    return existing;
                })
                .orElseGet(() -> new MonthlyBudget(findUser(ownerId), monthKey, request.amount()));
        return BudgetResponse.from(budgets.save(budget));
    }

    @Transactional(readOnly = true)
    public BigDecimal amount(UUID ownerId, YearMonth month) {
        return budgets.findByOwner_IdAndMonthKey(ownerId, month.toString())
                .map(MonthlyBudget::getAmount)
                .orElse(BigDecimal.ZERO);
    }

    @Transactional(readOnly = true)
    public BudgetResponse get(UUID ownerId, YearMonth month) {
        return budgets.findByOwner_IdAndMonthKey(ownerId, month.toString())
                .map(BudgetResponse::from)
                .orElse(new BudgetResponse(month.toString(), BigDecimal.ZERO, null));
    }

    private AppUser findUser(UUID ownerId) {
        return users.findById(ownerId).orElseThrow(() -> new ResourceNotFoundException("User"));
    }
}
