package com.expense.util;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 统一响应工具类
 */
public class ResponseUtil {

    private ResponseUtil() {}

    /**
     * 发送成功响应
     */
    public static void success(HttpServletResponse response, Object data) throws IOException {
        sendResponse(response, 200, "success", data);
    }

    /**
     * 发送成功响应（带自定义消息）
     */
    public static void success(HttpServletResponse response, String message, Object data) throws IOException {
        sendResponse(response, 200, message, data);
    }

    /**
     * 发送错误响应
     */
    public static void error(HttpServletResponse response, int code, String message) throws IOException {
        sendResponse(response, code, message, null);
    }

    /**
     * 发送 400 错误
     */
    public static void badRequest(HttpServletResponse response, String message) throws IOException {
        sendResponse(response, 400, message, null);
    }

    /**
     * 发送 401 错误
     */
    public static void unauthorized(HttpServletResponse response, String message) throws IOException {
        sendResponse(response, 401, message, null);
    }

    /**
     * 发送 404 错误
     */
    public static void notFound(HttpServletResponse response, String message) throws IOException {
        sendResponse(response, 404, message, null);
    }

    /**
     * 发送 500 错误
     */
    public static void serverError(HttpServletResponse response, String message) throws IOException {
        sendResponse(response, 500, message, null);
    }

    /**
     * 发送响应
     */
    private static void sendResponse(HttpServletResponse response, int code, String message, Object data) throws IOException {
        response.setStatus(code >= 400 ? code : 200);
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        result.put("code", code);
        result.put("message", message);
        if (data != null) {
            result.put("data", data);
        }

        response.getWriter().write(JsonUtil.toJson(result));
    }
}
