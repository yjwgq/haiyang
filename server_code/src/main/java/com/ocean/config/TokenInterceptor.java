package com.ocean.config;

import com.ocean.model.TokenEntity;
import com.ocean.repository.AuthRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Resource
    private AuthRepository authRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        if (uri.startsWith("/health") || 
            uri.equals("/users/login") || uri.equals("/yonghu/login") ||
            uri.startsWith("/file/download/") ||
            request.getMethod().equalsIgnoreCase("OPTIONS")) {
            return true;
        }
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            response.setStatus(401);
            return false;
        }
        TokenEntity t = authRepository.findByToken(token);
        if (t == null) {
            response.setStatus(401);
            return false;
        }
        // 将用户名设置到request属性中，供日志AOP使用
        request.setAttribute("username", t.getUsername());
        request.setAttribute("role", t.getRole());
        return true;
    }
}


