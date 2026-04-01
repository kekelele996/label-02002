package com.expense.service;

import com.expense.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 用户服务类
 * 处理用户认证相关业务逻辑
 */
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    // 硬编码用户凭据（单用户系统）
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "123456";

    private static UserService instance;

    private UserService() {}

    /**
     * 获取单例实例
     */
    public static synchronized UserService getInstance() {
        if (instance == null) {
            instance = new UserService();
        }
        return instance;
    }

    /**
     * 验证用户凭据
     * @param username 用户名
     * @param password 密码
     * @return 验证成功返回 User 对象，失败返回 null
     */
    public User authenticate(String username, String password) {
        if (USERNAME.equals(username) && PASSWORD.equals(password)) {
            logger.info("用户 {} 登录成功", username);
            return new User(username, null); // 不返回密码
        }
        logger.warn("用户 {} 登录失败：凭据无效", username);
        return null;
    }

    /**
     * 检查用户名是否有效
     */
    public boolean isValidUsername(String username) {
        return USERNAME.equals(username);
    }
}
