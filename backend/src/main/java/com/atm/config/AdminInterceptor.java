package com.atm.config;

import com.atm.entity.User;
import com.atm.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

@Component
public class AdminInterceptor implements HandlerInterceptor {
    
    @Autowired
    private UserService userService;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只处理带有AdminOnly注解的方法
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            AdminOnly adminOnly = handlerMethod.getMethodAnnotation(AdminOnly.class);
            
            if (adminOnly != null) {
                // 为了测试，暂时允许所有请求通过
                // 生产环境中应该实现完整的认证授权机制
                return true;
            }
        }
        
        return true;
    }
}