package com.sunilshetty.spendwise.budget;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonthlyBudgetRepository extends JpaRepository<MonthlyBudget, UUID> {

    Optional<MonthlyBudget> findByOwner_IdAndMonthKey(UUID ownerId, String monthKey);
}
