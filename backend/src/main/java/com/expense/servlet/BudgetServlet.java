package com.expense.servlet;

import com.expense.entity.Budget;
import com.expense.entity.BudgetExecution;
import com.expense.service.BudgetService;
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
import java.util.List;
import java.util.Map;

public class BudgetServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(BudgetServlet.class);
    private final BudgetService budgetService = BudgetService.getInstance();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String path = request.getServletPath();
            
            if (path.endsWith("/execution")) {
                String yearMonth = request.getParameter("yearMonth");
                
                List<BudgetExecution> executions = budgetService.getBudgetExecution(yearMonth);
                ResponseUtil.success(response, executions);
            } else {
                String yearMonth = request.getParameter("yearMonth");
                
                List<Budget> budgets = budgetService.queryBudgets(yearMonth);
                ResponseUtil.success(response, budgets);
            }
        } catch (Exception e) {
            logger.error("查询预算失败", e);
            ResponseUtil.serverError(response, "查询预算失败");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = JsonUtil.fromJson(sb.toString(), Map.class);

            Budget budget = new Budget();
            
            budget.setYearMonth((String) data.get("yearMonth"));
            budget.setCategory((String) data.get("category"));
            
            Object limitObj = data.get("limitAmount");
            if (limitObj != null) {
                budget.setLimitAmount(new BigDecimal(limitObj.toString()));
            }

            Budget created = budgetService.addBudget(budget);
            ResponseUtil.success(response, "创建成功", created);
        } catch (ValidationException e) {
            ResponseUtil.badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("创建预算失败", e);
            ResponseUtil.serverError(response, "创建预算失败");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            
            if (id == null || id.trim().isEmpty()) {
                ResponseUtil.badRequest(response, "预算ID不能为空");
                return;
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = JsonUtil.fromJson(sb.toString(), Map.class);

            Budget budget = new Budget();
            
            budget.setYearMonth((String) data.get("yearMonth"));
            budget.setCategory((String) data.get("category"));
            
            Object limitObj = data.get("limitAmount");
            if (limitObj != null) {
                budget.setLimitAmount(new BigDecimal(limitObj.toString()));
            }

            Budget updated = budgetService.updateBudget(id, budget);
            ResponseUtil.success(response, "更新成功", updated);
        } catch (ValidationException e) {
            ResponseUtil.badRequest(response, e.getMessage());
        } catch (NotFoundException e) {
            ResponseUtil.notFound(response, e.getMessage());
        } catch (Exception e) {
            logger.error("更新预算失败", e);
            ResponseUtil.serverError(response, "更新预算失败");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            
            if (id == null || id.trim().isEmpty()) {
                ResponseUtil.badRequest(response, "预算ID不能为空");
                return;
            }

            try {
                budgetService.deleteBudget(id);
                ResponseUtil.success(response, "删除成功", null);
            } catch (NotFoundException e) {
                ResponseUtil.notFound(response, e.getMessage());
            }
        } catch (Exception e) {
            logger.error("删除预算失败", e);
            ResponseUtil.serverError(response, "删除预算失败");
        }
    }
}
