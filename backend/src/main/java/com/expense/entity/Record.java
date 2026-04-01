package com.expense.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 收支记录实体类
 */
public class Record {
    private String id;
    private BigDecimal amount;
    private String type;        // "income" | "expense"
    private String category;
    private String remark;
    private String voucherFile;
    private LocalDateTime createTime;

    public Record() {}

    public Record(String id, BigDecimal amount, String type, String category, 
                  String remark, String voucherFile, LocalDateTime createTime) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.remark = remark;
        this.voucherFile = voucherFile;
        this.createTime = createTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getVoucherFile() {
        return voucherFile;
    }

    public void setVoucherFile(String voucherFile) {
        this.voucherFile = voucherFile;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
