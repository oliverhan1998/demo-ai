package com.sdcp.security;

import com.sdcp.common.constant.AppConstant;
import com.sdcp.common.exception.UnauthorizedException;
import com.sdcp.common.result.ResultCode;
import com.sdcp.common.util.JwtUtil;
import com.sdcp.common.util.SecurityUtil;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // Check for @RequireAdmin annotation (on method or class)
        RequireAdmin requireAdmin = handlerMethod.getMethodAnnotation(RequireAdmin.class);
        if (requireAdmin == null) {
            requireAdmin = handlerMethod.getBeanType().getAnnotation(RequireAdmin.class);
        }

        // Check for @RequireLogin annotation (on method or class)
        RequireLogin requireLogin = handlerMethod.getMethodAnnotation(RequireLogin.class);
        if (requireLogin == null) {
            requireLogin = handlerMethod.getBeanType().getAnnotation(RequireLogin.class);
        }

        // Extract token
        String authHeader = request.getHeader(AppConstant.AUTH_HEADER);
        String token = null;
        if (StringUtils.hasText(authHeader) && authHeader.startsWith(AppConstant.TOKEN_PREFIX)) {
            token = authHeader.substring(AppConstant.TOKEN_PREFIX.length());
        }

        // If token exists, always parse and set current user
        if (StringUtils.hasText(token)) {
            try {
                Long userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);
                String role = jwtUtil.getRoleFromToken(token);
                String tokenType = jwtUtil.getTokenTypeFromToken(token);

                if (userId != null && "access".equals(tokenType)) {
                    SecurityUtil.setCurrentUser(new LoginUser(userId, username, role));
                }
            } catch (ExpiredJwtException e) {
                if (requireLogin != null || requireAdmin != null) {
                    throw new UnauthorizedException("Token已过期");
                }
            } catch (Exception e) {
                log.warn("Token解析失败: {}", e.getMessage());
                if (requireLogin != null || requireAdmin != null) {
                    throw new UnauthorizedException("Token无效");
                }
            }
        }

        // Check @RequireAdmin
        if (requireAdmin != null) {
            LoginUser currentUser = SecurityUtil.getCurrentUser();
            if (currentUser == null) {
                throw new UnauthorizedException();
            }
            if (!AppConstant.ROLE_ADMIN.equals(currentUser.getRole())) {
                throw new UnauthorizedException("无管理员权限");
            }
        }

        // Check @RequireLogin
        if (requireLogin != null) {
            if (SecurityUtil.getCurrentUser() == null) {
                throw new UnauthorizedException();
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        SecurityUtil.clear();
    }
}
