package com.expense.servlet;

import com.expense.entity.Record;
import com.expense.service.FileService;
import com.expense.service.RecordService;
import com.expense.util.JsonUtil;
import com.expense.util.NotFoundException;
import com.expense.util.ResponseUtil;
import com.expense.util.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * 收支记录 Servlet
 * 处理收支记录的 CRUD 操作
 */
public class RecordServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RecordServlet.class);
    private final RecordService recordService = RecordService.getInstance();
    private final FileService fileService = FileService.getInstance();

    /**
     * GET /api/records - 查询记录列表
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String type = request.getParameter("type");
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");

            LocalDate startDate = parseDate(startDateStr);
            LocalDate endDate = parseDate(endDateStr);

            List<Record> records = recordService.queryRecords(type, startDate, endDate);
            ResponseUtil.success(response, records);
        } catch (Exception e) {
            logger.error("查询记录失败", e);
            ResponseUtil.serverError(response, "查询记录失败");
        }
    }

    /**
     * POST /api/records - 新增记录
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // 读取请求体
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            // 解析 JSON
            @SuppressWarnings("unchecked")
            Map<String, Object> data = JsonUtil.fromJson(sb.toString(), Map.class);

            Record record = new Record();
            
            // 解析金额
            Object amountObj = data.get("amount");
            if (amountObj != null) {
                record.setAmount(new BigDecimal(amountObj.toString()));
            }
            
            record.setType((String) data.get("type"));
            record.setCategory((String) data.get("category"));
            record.setRemark((String) data.get("remark"));
            record.setVoucherFile((String) data.get("voucherFile"));

            Record created = recordService.addRecord(record);
            ResponseUtil.success(response, "创建成功", created);
        } catch (ValidationException e) {
            ResponseUtil.badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("创建记录失败", e);
            ResponseUtil.serverError(response, "创建记录失败");
        }
    }

    /**
     * DELETE /api/records?id={id} - 删除记录
     */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            
            if (id == null || id.trim().isEmpty()) {
                ResponseUtil.badRequest(response, "记录ID不能为空");
                return;
            }

            // 获取记录，检查是否有关联凭证
            try {
                Record record = recordService.getRecord(id);
                String voucherFile = record.getVoucherFile();
                
                // 删除记录
                recordService.deleteRecord(id);
                
                // 删除关联的凭证文件
                if (voucherFile != null && !voucherFile.isEmpty()) {
                    fileService.deleteFile(voucherFile);
                }
                
                ResponseUtil.success(response, "删除成功", null);
            } catch (NotFoundException e) {
                ResponseUtil.notFound(response, e.getMessage());
            }
        } catch (Exception e) {
            logger.error("删除记录失败", e);
            ResponseUtil.serverError(response, "删除记录失败");
        }
    }

    /**
     * 解析日期字符串
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            logger.warn("日期格式错误: {}", dateStr);
            return null;
        }
    }
}
