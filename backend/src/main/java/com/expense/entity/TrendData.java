package com.expense.entity;

import java.math.BigDecimal;

/**
 * 趋势统计数据实体类
 */
public class TrendData {
    private String month;       // "2024-01"
    private BigDecimal income;
    private BigDecimal expense;

    public TrendData() {}

    public TrendData(String month, BigDecimal income, BigDecimal expense) {
        this.month = month;
        this.income = income;
        this.expense = expense;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public void setIncome(BigDecimal income) {
        this.income = income;
    }

    public BigDecimal getExpense() {
        return expense;
    }

    public void setExpense(BigDecimal expense) {
        this.expense = expense;
    }
}
