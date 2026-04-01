package com.expense.service;

import com.expense.entity.Budget;
import com.expense.entity.Category;
import com.expense.entity.Record;
import com.expense.util.NotFoundException;
import com.expense.util.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
                .anyMatch(b -> b.getYearMonth().equals(budget.getYearMonth())
                        && b.getCategory().equals(budget.getCategory()));
        if (exists) {
            throw new ValidationException("该月份该分类已存在预算设置");
        }

        budget.setId(UUID.randomUUID().toString());
        budget.setSpentAmount(calculateSpentAmount(budget.getYearMonth(), budget.getCategory()));

        budgets.put(budget.getId(), budget);
        logger.info("新增预算: id={}, yearMonth={}, category={}, limitAmount={}",
                budget.getId(), budget.getYearMonth(), budget.getCategory(), budget.getLimitAmount());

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
                        && b.getYearMonth().equals(budget.getYearMonth())
                        && b.getCategory().equals(budget.getCategory()));
        if (duplicate) {
            throw new ValidationException("该月份该分类已存在预算设置");
        }

        existing.setYearMonth(budget.getYearMonth());
        existing.setCategory(budget.getCategory());
        existing.setLimitAmount(budget.getLimitAmount());
        existing.setSpentAmount(calculateSpentAmount(budget.getYearMonth(), budget.getCategory()));

        logger.info("更新预算: id={}, yearMonth={}, category={}, limitAmount={}",
                id, existing.getYearMonth(), existing.getCategory(), existing.getLimitAmount());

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

    public List<Budget> getBudgetsByMonth(String yearMonth) {
        if (yearMonth == null || yearMonth.trim().isEmpty()) {
            throw new ValidationException("年月不能为空");
        }

        return budgets.values().stream()
                .filter(b -> b.getYearMonth().equals(yearMonth))
                .peek(b -> b.setSpentAmount(calculateSpentAmount(b.getYearMonth(), b.getCategory())))
                .sorted(Comparator.comparing(Budget::getCategory))
                .collect(Collectors.toList());
    }

    public List<Budget> getAllBudgets() {
        return budgets.values().stream()
                .peek(b -> b.setSpentAmount(calculateSpentAmount(b.getYearMonth(), b.getCategory())))
                .sorted(Comparator.comparing(Budget::getYearMonth).reversed()
                        .thenComparing(Budget::getCategory))
                .collect(Collectors.toList());
    }

    private BigDecimal calculateSpentAmount(String yearMonth, String category) {
        List<Record> records = recordService.getAllRecords();
        return records.stream()
                .filter(r -> "expense".equals(r.getType()))
                .filter(r -> r.getCategory().equals(category))
                .filter(r -> {
                    String recordYearMonth = r.getCreateTime().toLocalDate().toString().substring(0, 7);
                    return recordYearMonth.equals(yearMonth);
                })
                .map(Record::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateBudget(Budget budget) {
        if (budget.getYearMonth() == null || budget.getYearMonth().isEmpty()) {
            throw new ValidationException("年月不能为空");
        }
        try {
            YearMonth.parse(budget.getYearMonth());
        } catch (DateTimeParseException e) {
            throw new ValidationException("年月格式错误，应为 YYYY-MM 格式");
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
