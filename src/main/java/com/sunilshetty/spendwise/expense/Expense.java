package com.sunilshetty.spendwise.expense;

import com.sunilshetty.spendwise.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ExpenseCategory category;

    @Column(name = "spent_on", nullable = false)
    private LocalDate spentOn;

    @Column(length = 250)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Expense() {
    }

    public Expense(AppUser owner, BigDecimal amount, ExpenseCategory category, LocalDate spentOn, String note) {
        this.owner = owner;
        this.amount = amount;
        this.category = category;
        this.spentOn = spentOn;
        this.note = note;
        this.createdAt = Instant.now();
    }

    public void update(BigDecimal amount, ExpenseCategory category, LocalDate spentOn, String note) {
        this.amount = amount;
        this.category = category;
        this.spentOn = spentOn;
        this.note = note;
    }

    public UUID getId() { return id; }
    public AppUser getOwner() { return owner; }
    public BigDecimal getAmount() { return amount; }
    public ExpenseCategory getCategory() { return category; }
    public LocalDate getSpentOn() { return spentOn; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
