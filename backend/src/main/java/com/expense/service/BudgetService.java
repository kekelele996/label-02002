package com.expense.service;

import com.expense.entity.Budget;
import com.expense.entity.Category;
import com.expense.entity.Record;
import com.expense.util.NotFoundException;
import com.expense.util.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BudgetService {
    private static final Logger logger = LoggerFactory.getLogger(BudgetService.class);

    private final Map<String, Budget> budgets = new ConcurrentHashMap<>();
    private final RecordService recordService = RecordService.getInstance();

    private static BudgetService instance;

    private BudgetService() {}

    public static synchronized BudgetService getInstance() {
        if (instance == null) {
            instance = new BudgetService();
        }
        return instance;
    }

    public Budget addBudget(Budget budget) {
        validateBudget(budget);

        boolean exists = budgets.values().stream()
                .anyMatch(b -> b.getMonth().equals(budget.getMonth())
                        && b.getCategory().equals(budget.getCategory()));
        if (exists) {
            throw new ValidationException("该月份该分类已存在预算设置");
        }

        budget.setId(UUID.randomUUID().toString());
        budget.setCreateTime(LocalDateTime.now());
        budget.setUpdateTime(LocalDateTime.now());

        budgets.put(budget.getId(), budget);
        logger.info("新增预算: id={}, month={}, category={}, limit={}",
                budget.getId(), budget.getMonth(), budget.getCategory(), budget.getLimitAmount());

        return budget;
    }

    public Budget updateBudget(String id, Budget budget) {
        Budget existing = budgets.get(id);
        if (existing == null) {
            throw new NotFoundException("预算不存在: " + id);
        }

        validateBudget(budget);

        boolean duplicate = budgets.values().stream()
                .anyMatch(b -> !b.getId().equals(id)
                        && b.getMonth().equals(budget.getMonth())
                        && b.getCategory().equals(budget.getCategory()));
        if (duplicate) {
            throw new ValidationException("该月份该分类已存在预算设置");
        }

        existing.setMonth(budget.getMonth());
        existing.setCategory(budget.getCategory());
        existing.setLimitAmount(budget.getLimitAmount());
        existing.setUpdateTime(LocalDateTime.now());

        logger.info("更新预算: id={}, month={}, category={}, limit={}",
                id, existing.getMonth(), existing.getCategory(), existing.getLimitAmount());

        return existing;
    }

    public boolean deleteBudget(String id) {
        Budget removed = budgets.remove(id);
        if (removed == null) {
            throw new NotFoundException("预算不存在: " + id);
        }
        logger.info("删除预算: id={}", id);
        return true;
    }

    public Budget getBudget(String id) {
        Budget budget = budgets.get(id);
        if (budget == null) {
            throw new NotFoundException("预算不存在: " + id);
        }
        return budget;
    }

    public List<Budget> getBudgetsByMonth(String month) {
        return budgets.values().stream()
                .filter(b -> b.getMonth().equals(month))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getBudgetExecution(String month) {
        List<Budget> monthBudgets = getBudgetsByMonth(month);
        List<Record> monthRecords = getMonthExpenseRecords(month);

        Map<String, BigDecimal> categorySpent = monthRecords.stream()
                .collect(Collectors.groupingBy(
                        Record::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Record::getAmount, BigDecimal::add)
                ));

        return monthBudgets.stream().map(budget -> {
            BigDecimal spent = categorySpent.getOrDefault(budget.getCategory(), BigDecimal.ZERO);
            BigDecimal remaining = budget.getLimitAmount().subtract(spent);
            boolean overspent = remaining.compareTo(BigDecimal.ZERO) < 0;

            Map<String, Object> result = new HashMap<>();
            result.put("id", budget.getId());
            result.put("category", budget.getCategory());
            result.put("limitAmount", budget.getLimitAmount());
            result.put("spentAmount", spent);
            result.put("remainingAmount", remaining);
            result.put("overspent", overspent);
            result.put("usageRate", budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0
                    ? spent.divide(budget.getLimitAmount(), 4, BigDecimal.ROUND_HALF_UP)
                    : BigDecimal.ZERO);
            return result;
        }).collect(Collectors.toList());
    }

    private List<Record> getMonthExpenseRecords(String month) {
        try {
            YearMonth ym = YearMonth.parse(month);
            LocalDate startDate = ym.atDay(1);
            LocalDate endDate = ym.atEndOfMonth();
            return recordService.queryRecords("expense", startDate, endDate);
        } catch (DateTimeParseException e) {
            throw new ValidationException("月份格式错误，请使用 yyyy-MM 格式");
        }
    }

    private void validateBudget(Budget budget) {
        if (budget.getMonth() == null || budget.getMonth().isEmpty()) {
            throw new ValidationException("月份不能为空");
        }
        try {
            YearMonth.parse(budget.getMonth());
        } catch (DateTimeParseException e) {
            throw new ValidationException("月份格式错误，请使用 yyyy-MM 格式");
        }
        if (budget.getCategory() == null || budget.getCategory().isEmpty()) {
            throw new ValidationException("分类不能为空");
        }
        if (!Category.isValid(budget.getCategory())) {
            throw new ValidationException("无效的分类: " + budget.getCategory());
        }
        if (budget.getLimitAmount() == null || budget.getLimitAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("预算金额必须大于0");
        }
    }

    public void clearAll() {
        budgets.clear();
    }
}
