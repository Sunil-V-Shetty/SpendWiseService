package com.sunilshetty.spendwise.expense;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    List<Expense> findAllByOwner_IdAndSpentOnBetweenOrderBySpentOnDescCreatedAtDesc(
            UUID ownerId, LocalDate from, LocalDate to);

    Optional<Expense> findByIdAndOwner_Id(UUID id, UUID ownerId);
}
