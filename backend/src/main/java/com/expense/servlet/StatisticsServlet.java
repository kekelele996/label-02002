package com.expense.servlet;

import com.expense.service.StatisticsService;
import com.expense.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * 统计 Servlet
 * 处理收支数据的统计查询
 */
public class StatisticsServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(StatisticsServlet.class);
    private final StatisticsService statisticsService = StatisticsService.getInstance();

    /**
     * GET /api/statistics/category - 分类统计
     * GET /api/statistics/trend - 趋势统计
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        try {
            if (path.endsWith("/category")) {
                handleCategoryStatistics(request, response);
            } else if (path.endsWith("/trend")) {
                handleTrendStatistics(request, response);
            } else {
                ResponseUtil.notFound(response, "未知的统计接口");
            }
        } catch (Exception e) {
            logger.error("统计查询失败", e);
            ResponseUtil.serverError(response, "统计查询失败");
        }
    }

    /**
     * 处理分类统计请求
     */
    private void handleCategoryStatistics(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String type = request.getParameter("type");
        String yearStr = request.getParameter("year");
        String monthStr = request.getParameter("month");

        // 默认当前月份
        YearMonth yearMonth = YearMonth.now();
        
        if (yearStr != null && monthStr != null) {
            try {
                int year = Integer.parseInt(yearStr);
                int month = Integer.parseInt(monthStr);
                yearMonth = YearMonth.of(year, month);
            } catch (NumberFormatException | java.time.DateTimeException e) {
                ResponseUtil.badRequest(response, "无效的年月参数");
                return;
            }
        }

        Map<String, Object> data = statisticsService.getCategoryStatistics(
                type, yearMonth.getYear(), yearMonth.getMonthValue());
        ResponseUtil.success(response, data);
    }

    /**
     * 处理趋势统计请求
     */
    private void handleTrendStatistics(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");

        LocalDate startDate;
        LocalDate endDate;

        // 默认最近6个月
        if (startDateStr == null || endDateStr == null) {
            endDate = LocalDate.now();
            startDate = endDate.minusMonths(5).withDayOfMonth(1);
        } else {
            try {
                startDate = LocalDate.parse(startDateStr);
                endDate = LocalDate.parse(endDateStr);
            } catch (DateTimeParseException e) {
                ResponseUtil.badRequest(response, "无效的日期格式，请使用 yyyy-MM-dd");
                return;
            }
        }

        // 验证日期范围
        if (startDate.isAfter(endDate)) {
            ResponseUtil.badRequest(response, "开始日期不能晚于结束日期");
            return;
        }

        Map<String, Object> data = statisticsService.getTrendStatistics(startDate, endDate);
        ResponseUtil.success(response, data);
    }
}
