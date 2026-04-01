package com.expense.servlet;

import com.expense.entity.User;
import com.expense.service.UserService;
import com.expense.util.JsonUtil;
import com.expense.util.ResponseUtil;
import com.expense.util.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录 Servlet
 * 处理用户登录、登出和登录状态检查
 */
public class LoginServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(LoginServlet.class);
    private final UserService userService = UserService.getInstance();

    /**
     * GET /api/login - 获取当前登录状态
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            Map<String, Object> data = new HashMap<>();
            data.put("username", user.getUsername());
            data.put("isLoggedIn", true);
            ResponseUtil.success(response, data);
        } else {
            Map<String, Object> data = new HashMap<>();
            data.put("isLoggedIn", false);
            ResponseUtil.success(response, data);
        }
    }

    /**
     * POST /api/login - 用户登录
     * POST /api/logout - 用户登出
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        try {
            if ("/api/logout".equals(path)) {
                handleLogout(request, response);
            } else {
                handleLogin(request, response);
            }
        } catch (ValidationException e) {
            ResponseUtil.badRequest(response, e.getMessage());
        } catch (Exception e) {
            logger.error("处理请求时发生错误", e);
            ResponseUtil.serverError(response, "服务器内部错误");
        }
    }

    /**
     * 处理登录请求
     */
    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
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
        Map<String, String> credentials = JsonUtil.fromJson(sb.toString(), Map.class);
        
        String username = credentials.get("username");
        String password = credentials.get("password");

        // 验证参数
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("密码不能为空");
        }

        // 验证凭据
        User user = userService.authenticate(username, password);
        
        if (user != null) {
            // 创建 Session
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            
            Map<String, Object> data = new HashMap<>();
            data.put("username", user.getUsername());
            ResponseUtil.success(response, "登录成功", data);
            logger.info("用户 {} 登录成功，Session ID: {}", username, session.getId());
        } else {
            ResponseUtil.badRequest(response, "用户名或密码错误");
        }
    }

    /**
     * 处理登出请求
     */
    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        
        if (session != null) {
            String username = "";
            User user = (User) session.getAttribute("user");
            if (user != null) {
                username = user.getUsername();
            }
            session.invalidate();
            logger.info("用户 {} 已登出", username);
        }
        
        ResponseUtil.success(response, "登出成功", null);
    }
}
