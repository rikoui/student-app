package com.pers.aiday01.common.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录拦截器
 * <p>
 * 拦截所有 API 请求，校验 Session 中是否存在 adminId。
 * 登录页、登录接口等公开接口通过 excludePaths 排除。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /** 不需要登录即可访问的路径前缀 */
    private static final String[] EXCLUDE_PATHS = {
            "/api/auth/login",
            "/api/auth/check",
            "/static/",
            "/css/",
            "/js/",
            "/uploads/"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果是公开接口，直接放行
        String uri = request.getRequestURI();
        for (String path : EXCLUDE_PATHS) {
            if (uri.startsWith(path)) {
                return true;
            }
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminId") == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> body = new HashMap<>();
            body.put("code", 401);
            body.put("message", "未登录");
            body.put("data", null);
            response.getWriter().write(mapper.writeValueAsString(body));
            return false;
        }
        return true;
    }
}
