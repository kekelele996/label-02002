package com.expense.entity;

/**
 * 收支分类枚举
 */
public enum Category {
    FOOD("餐饮"),
    TRANSPORT("交通"),
    SALARY("工资"),
    SHOPPING("购物"),
    ENTERTAINMENT("娱乐"),
    MEDICAL("医疗"),
    EDUCATION("教育"),
    OTHER("其他");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * 根据显示名称获取枚举
     */
    public static Category fromDisplayName(String displayName) {
        for (Category category : values()) {
            if (category.displayName.equals(displayName)) {
                return category;
            }
        }
        return OTHER;
    }

    /**
     * 检查分类名称是否有效
     */
    public static boolean isValid(String categoryName) {
        for (Category category : values()) {
            if (category.displayName.equals(categoryName) || category.name().equals(categoryName)) {
                return true;
            }
        }
        return false;
    }
}
