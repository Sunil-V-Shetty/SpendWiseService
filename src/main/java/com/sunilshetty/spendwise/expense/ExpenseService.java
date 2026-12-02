package com.sunilshetty.spendwise.expense;

import com.sunilshetty.spendwise.core.ResourceNotFoundException;
import com.sunilshetty.spendwise.user.AppUser;
import com.sunilshetty.spendwise.user.AppUserRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenses;
    private final AppUserRepository users;

    public ExpenseService(ExpenseRepository expenses, AppUserRepository users) {
        this.expenses = expenses;
        this.users = users;
    }

    @Transactional
    public ExpenseResponse create(UUID ownerId, ExpenseRequest request) {
        AppUser owner = findUser(ownerId);
        Expense saved = expenses.save(new Expense(owner, request.amount(), request.category(),
                request.spentOn(), normalizeNote(request.note())));
        return ExpenseResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(UUID ownerId, YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        return expenses.findAllByOwner_IdAndSpentOnBetweenOrderBySpentOnDescCreatedAtDesc(ownerId, from, to)
                .stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse get(UUID ownerId, UUID expenseId) {
        return ExpenseResponse.from(findExpense(ownerId, expenseId));
    }

    @Transactional
    public ExpenseResponse update(UUID ownerId, UUID expenseId, ExpenseRequest request) {
        Expense expense = findExpense(ownerId, expenseId);
        expense.update(request.amount(), request.category(), request.spentOn(), normalizeNote(request.note()));
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public void delete(UUID ownerId, UUID expenseId) {
        expenses.delete(findExpense(ownerId, expenseId));
    }

    @Transactional(readOnly = true)
    public List<java.math.BigDecimal> amounts(UUID ownerId, YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        return expenses.findAllByOwner_IdAndSpentOnBetweenOrderBySpentOnDescCreatedAtDesc(ownerId, from, to)
                .stream()
                .map(Expense::getAmount)
                .toList();
    }

    private Expense findExpense(UUID ownerId, UUID expenseId) {
        return expenses.findByIdAndOwner_Id(expenseId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense"));
    }

    private AppUser findUser(UUID ownerId) {
        return users.findById(ownerId).orElseThrow(() -> new ResourceNotFoundException("User"));
    }

    private String normalizeNote(String note) {
        if (note == null || note.isBlank()) return null;
        return note.trim();
    }
}
