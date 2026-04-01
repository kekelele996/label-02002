package com.expense.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Budget {
    private String id;
    private String month;
    private String category;
    private BigDecimal limitAmount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Budget() {}

    public Budget(String id, String month, String category, BigDecimal limitAmount,
                  LocalDateTime createTime, LocalDateTime updateTime) {
        this.id = id;
        this.month = month;
        this.category = category;
        this.limitAmount = limitAmount;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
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

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
