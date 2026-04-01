package com.expense.service;

import com.expense.entity.Budget;
import com.expense.entity.BudgetExecution;
import com.expense.entity.Category;
import com.expense.entity.Record;
import com.expense.util.NotFoundException;
import com.expense.util.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
        
        String key = budget.getYearMonth() + "_" + budget.getCategory();
        Optional<Budget> existing = budgets.values().stream()
                .filter(b -> (b.getYearMonth() + "_" + b.getCategory()).equals(key))
                .findFirst();
        
        if (existing.isPresent()) {
            throw new ValidationException("该月份该分类已存在预算");
        }
        
        budget.setId(UUID.randomUUID().toString());
        budget.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        budgets.put(budget.getId(), budget);
        logger.info("新增预算: id={}, yearMonth={}, category={}, limitAmount={}", 
                budget.getId(), budget.getYearMonth(), budget.getCategory(), budget.getLimitAmount());
        
        return budget;
    }

    public Budget updateBudget(String id, Budget budget) {
        Budget existing = getBudget(id);
        
        validateBudget(budget);
        
        String key = budget.getYearMonth() + "_" + budget.getCategory();
        Optional<Budget> duplicate = budgets.values().stream()
                .filter(b -> !b.getId().equals(id) && (b.getYearMonth() + "_" + b.getCategory()).equals(key))
                .findFirst();
        
        if (duplicate.isPresent()) {
            throw new ValidationException("该月份该分类已存在其他预算");
        }
        
        existing.setYearMonth(budget.getYearMonth());
        existing.setCategory(budget.getCategory());
        existing.setLimitAmount(budget.getLimitAmount());
        
        logger.info("更新预算: id={}, yearMonth={}, category={}, limitAmount={}", 
                existing.getId(), existing.getYearMonth(), existing.getCategory(), existing.getLimitAmount());
        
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

    public List<Budget> queryBudgets(String yearMonth) {
        return budgets.values().stream()
                .filter(b -> yearMonth == null || yearMonth.isEmpty() || yearMonth.equals(b.getYearMonth()))
                .sorted(Comparator.comparing(Budget::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    public List<BudgetExecution> getBudgetExecution(String yearMonth) {
        List<Budget> monthBudgets = queryBudgets(yearMonth);
        
        if (monthBudgets.isEmpty()) {
            return Collections.emptyList();
        }
        
        LocalDate startDate = LocalDate.parse(yearMonth + "-01");
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        
        List<Record> expenseRecords = recordService.queryRecords("expense", startDate, endDate);
        
        Map<String, BigDecimal> categorySpending = expenseRecords.stream()
                .collect(Collectors.groupingBy(
                        Record::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Record::getAmount, BigDecimal::add)
                ));
        
        return monthBudgets.stream()
                .map(budget -> {
                    BigDecimal spent = categorySpending.getOrDefault(budget.getCategory(), BigDecimal.ZERO);
                    return new BudgetExecution(budget.getId(), budget.getYearMonth(), 
                            budget.getCategory(), budget.getLimitAmount(), spent);
                })
                .collect(Collectors.toList());
    }

    private void validateBudget(Budget budget) {
        if (budget.getYearMonth() == null || budget.getYearMonth().isEmpty()) {
            throw new ValidationException("年月不能为空");
        }
        if (!budget.getYearMonth().matches("\\d{4}-\\d{2}")) {
            throw new ValidationException("年月格式错误，应为 YYYY-MM");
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
