package com.sunilshetty.spendwise.budget;

import com.sunilshetty.spendwise.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "monthly_budgets", uniqueConstraints = @UniqueConstraint(
        name = "uk_monthly_budgets_owner_month", columnNames = {"owner_id", "month_key"}))
public class MonthlyBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    @Column(name = "month_key", nullable = false, length = 7)
    private String monthKey;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected MonthlyBudget() {
    }

    public MonthlyBudget(AppUser owner, String monthKey, BigDecimal amount) {
        this.owner = owner;
        this.monthKey = monthKey;
        this.amount = amount;
        this.updatedAt = Instant.now();
    }

    public void updateAmount(BigDecimal amount) {
        this.amount = amount;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public AppUser getOwner() { return owner; }
    public String getMonthKey() { return monthKey; }
    public BigDecimal getAmount() { return amount; }
    public Instant getUpdatedAt() { return updatedAt; }
}
