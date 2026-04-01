package com.expense.service;

import com.expense.entity.Record;
import com.expense.entity.TrendData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计服务类
 * 处理收支数据的统计分析
 */
public class StatisticsService {
    private static final Logger logger = LoggerFactory.getLogger(StatisticsService.class);
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    
    private final RecordService recordService = RecordService.getInstance();
    
    private static StatisticsService instance;

    private StatisticsService() {}

    /**
     * 获取单例实例
     */
    public static synchronized StatisticsService getInstance() {
        if (instance == null) {
            instance = new StatisticsService();
        }
        return instance;
    }

    /**
     * 获取分类统计数据
     * @param type 类型筛选（income/expense），为空则统计所有
     * @param year 年份
     * @param month 月份
     * @return 包含 labels 和 values 的 Map
     */
    public Map<String, Object> getCategoryStatistics(String type, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<Record> records = recordService.queryRecords(type, startDate, endDate);
        
        // 按分类汇总金额
        Map<String, BigDecimal> categorySum = records.stream()
                .collect(Collectors.groupingBy(
                        Record::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Record::getAmount, BigDecimal::add)
                ));

        // 转换为 ECharts 格式
        List<String> labels = new ArrayList<>(categorySum.keySet());
        List<BigDecimal> values = labels.stream()
                .map(categorySum::get)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("values", values);
        
        logger.info("分类统计: year={}, month={}, type={}, categories={}", year, month, type, labels.size());
        return result;
    }

    /**
     * 获取趋势统计数据
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 包含 months、income、expense 的 Map
     */
    public Map<String, Object> getTrendStatistics(LocalDate startDate, LocalDate endDate) {
        List<Record> records = recordService.queryRecords(null, startDate, endDate);
        
        // 按月份分组
        Map<String, TrendData> monthlyData = new TreeMap<>();
        
        // 初始化所有月份
        YearMonth start = YearMonth.from(startDate);
        YearMonth end = YearMonth.from(endDate);
        YearMonth current = start;
        while (!current.isAfter(end)) {
            String monthKey = current.format(MONTH_FORMATTER);
            monthlyData.put(monthKey, new TrendData(monthKey, BigDecimal.ZERO, BigDecimal.ZERO));
            current = current.plusMonths(1);
        }
        
        // 汇总数据
        for (Record record : records) {
            String monthKey = record.getCreateTime().format(MONTH_FORMATTER);
            TrendData data = monthlyData.get(monthKey);
            if (data != null) {
                if ("income".equals(record.getType())) {
                    data.setIncome(data.getIncome().add(record.getAmount()));
                } else if ("expense".equals(record.getType())) {
                    data.setExpense(data.getExpense().add(record.getAmount()));
                }
            }
        }

        // 转换为 ECharts 格式
        List<String> months = new ArrayList<>(monthlyData.keySet());
        List<BigDecimal> income = months.stream()
                .map(m -> monthlyData.get(m).getIncome())
                .collect(Collectors.toList());
        List<BigDecimal> expense = months.stream()
                .map(m -> monthlyData.get(m).getExpense())
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("months", months);
        result.put("income", income);
        result.put("expense", expense);
        
        logger.info("趋势统计: startDate={}, endDate={}, months={}", startDate, endDate, months.size());
        return result;
    }
}
