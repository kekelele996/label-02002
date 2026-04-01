package com.expense.entity;

import java.math.BigDecimal;

public class Budget {
    private String id;
    private String yearMonth;
    private String category;
    private BigDecimal limitAmount;
    private BigDecimal spentAmount;

    public Budget() {}

    public Budget(String id, String yearMonth, String category, BigDecimal limitAmount) {
        this.id = id;
        this.yearMonth = yearMonth;
        this.category = category;
        this.limitAmount = limitAmount;
        this.spentAmount = BigDecimal.ZERO;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(String yearMonth) {
        this.yearMonth = yearMonth;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public BigDecimal getSpentAmount() {
        return spentAmount;
    }

    public void setSpentAmount(BigDecimal spentAmount) {
        this.spentAmount = spentAmount;
    }

    public BigDecimal getRemainingAmount() {
        return limitAmount.subtract(spentAmount);
    }

    public boolean isOverBudget() {
        return spentAmount.compareTo(limitAmount) > 0;
    }
}
