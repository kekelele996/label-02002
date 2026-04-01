package com.expense.service;

import com.expense.entity.Category;
import com.expense.entity.Record;
import com.expense.util.NotFoundException;
import com.expense.util.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 收支记录服务类
 * 处理收支记录的 CRUD 操作
 */
public class RecordService {
    private static final Logger logger = LoggerFactory.getLogger(RecordService.class);
    
    // 内存存储
    private final Map<String, Record> records = new ConcurrentHashMap<>();
    
    private static RecordService instance;

    private RecordService() {}

    /**
     * 获取单例实例
     */
    public static synchronized RecordService getInstance() {
        if (instance == null) {
            instance = new RecordService();
        }
        return instance;
    }

    /**
     * 新增收支记录
     */
    public Record addRecord(Record record) {
        // 验证必填字段
        validateRecord(record);
        
        // 生成 UUID 和创建时间
        record.setId(UUID.randomUUID().toString());
        record.setCreateTime(LocalDateTime.now());
        
        records.put(record.getId(), record);
        logger.info("新增收支记录: id={}, type={}, amount={}, category={}", 
                record.getId(), record.getType(), record.getAmount(), record.getCategory());
        
        return record;
    }

    /**
     * 查询收支记录
     * @param type 类型筛选（income/expense），为空则不筛选
     * @param startDate 开始日期，为空则不筛选
     * @param endDate 结束日期，为空则不筛选
     * @return 按创建时间降序排列的记录列表
     */
    public List<Record> queryRecords(String type, LocalDate startDate, LocalDate endDate) {
        return records.values().stream()
                .filter(r -> type == null || type.isEmpty() || type.equals(r.getType()))
                .filter(r -> startDate == null || !r.getCreateTime().toLocalDate().isBefore(startDate))
                .filter(r -> endDate == null || !r.getCreateTime().toLocalDate().isAfter(endDate))
                .sorted(Comparator.comparing(Record::getCreateTime).reversed())
                .collect(Collectors.toList());
    }

    /**
     * 获取单条记录
     */
    public Record getRecord(String id) {
        Record record = records.get(id);
        if (record == null) {
            throw new NotFoundException("记录不存在: " + id);
        }
        return record;
    }

    /**
     * 删除记录
     */
    public boolean deleteRecord(String id) {
        Record removed = records.remove(id);
        if (removed == null) {
            throw new NotFoundException("记录不存在: " + id);
        }
        logger.info("删除收支记录: id={}", id);
        return true;
    }

    /**
     * 获取所有记录（用于统计）
     */
    public List<Record> getAllRecords() {
        return List.copyOf(records.values());
    }

    /**
     * 验证记录必填字段
     */
    private void validateRecord(Record record) {
        if (record.getAmount() == null || record.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("金额必须大于0");
        }
        if (record.getType() == null || record.getType().isEmpty()) {
            throw new ValidationException("类型不能为空");
        }
        if (!"income".equals(record.getType()) && !"expense".equals(record.getType())) {
            throw new ValidationException("类型必须是 income 或 expense");
        }
        if (record.getCategory() == null || record.getCategory().isEmpty()) {
            throw new ValidationException("分类不能为空");
        }
        if (!Category.isValid(record.getCategory())) {
            throw new ValidationException("无效的分类: " + record.getCategory());
        }
    }

    /**
     * 清空所有记录（用于测试）
     */
    public void clearAll() {
        records.clear();
    }
}
