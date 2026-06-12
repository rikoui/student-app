package com.pers.aiday01.service;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 管理员登录，验证用户名和密码
     *
     * @param username 用户名
     * @param password 密码
     * @return 管理员 ID
     */
    Long login(String username, String password);
}
