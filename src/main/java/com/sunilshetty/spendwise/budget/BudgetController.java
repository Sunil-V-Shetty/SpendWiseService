package com.sunilshetty.spendwise.budget;

import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetService budgets;

    public BudgetController(BudgetService budgets) {
        this.budgets = budgets;
    }

    @GetMapping("/{month}")
    public BudgetResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable YearMonth month) {
        return budgets.get(userId(jwt), month);
    }

    @PutMapping("/{month}")
    public BudgetResponse set(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable YearMonth month,
            @Valid @RequestBody BudgetRequest request) {
        return budgets.set(userId(jwt), month, request);
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
