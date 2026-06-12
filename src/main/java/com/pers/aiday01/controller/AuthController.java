package com.pers.aiday01.controller;

import com.pers.aiday01.common.result.Result;
import com.pers.aiday01.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 管理员登录
     *
     * @param body username 和 password
     * @param session HTTP Session
     * @param response HTTP 响应
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body, HttpSession session, HttpServletResponse response) {
        String username = body.get("username");
        String password = body.get("password");

        Long adminId = authService.login(username, password);

        // 将管理员 ID 和用户名存入 Session
        session.setAttribute("adminId", adminId);
        session.setAttribute("username", username);
        // 在响应头中设置 app-id 为用户名
        response.setHeader("app-id", username);
        log.info("管理员登录成功: {}", username);

        return Result.success(Map.of(
                "adminId", adminId,
                "username", username
        ));
    }

    /**
     * 管理员登出
     *
     * @param session HTTP Session
     * @return 操作结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        log.info("管理员登出");
        return Result.success();
    }

    /**
     * 校验登录状态
     *
     * @param session HTTP Session
     * @return 已登录返回管理员信息，未登录返回未登录错误
     */
    @GetMapping("/check")
    public Result<Map<String, Object>> checkLogin(HttpSession session) {
        Object adminId = session.getAttribute("adminId");
        if (adminId == null) {
            return Result.fail(401, "未登录");
        }
        return Result.success(Map.of(
                "adminId", adminId,
                "logged", true,
                "username", session.getAttribute("username")
        ));
    }
}
