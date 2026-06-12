package com.pers.aiday01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pers.aiday01.common.exception.BusinessException;
import com.pers.aiday01.common.result.ResultCode;
import com.pers.aiday01.entity.Admin;
import com.pers.aiday01.mapper.AdminMapper;
import com.pers.aiday01.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AdminMapper adminMapper;

    @Override
    public Long login(String username, String password) {
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>()
                        .eq(Admin::getUsername, username)
        );
        if (admin == null) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        if (!admin.getPassword().equals(password)) {
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        log.info("管理员登录成功: {}", username);
        return admin.getId();
    }
}
