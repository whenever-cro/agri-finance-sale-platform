package com.rongxiaotong.security;

import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/** 登录校验 + RBAC 角色校验；JWT 放在 Authorization: Bearer &lt;token&gt; 中。 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        try {
            JwtUtil.JwtPayload payload = jwtUtil.parse(header.substring(7));
            UserContext.set(payload.getUserId(), payload.getUsername(), payload.getRole());
        } catch (Exception e) {
            log.debug("JWT 校验失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.UNAUTHORIZED, "令牌无效或已过期");
        }
        checkRole(handler);
        return true;
    }

    private void checkRole(Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return;
        }
        HandlerMethod hm = (HandlerMethod) handler;
        RequireRole annotation = hm.getMethodAnnotation(RequireRole.class);
        if (annotation == null) {
            annotation = hm.getBeanType().getAnnotation(RequireRole.class);
        }
        if (annotation == null || annotation.value().length == 0) {
            return;
        }
        Integer role = UserContext.getRole();
        boolean allowed = Arrays.stream(annotation.value())
                .anyMatch(r -> r.getCode() == (role == null ? -1 : role));
        if (!allowed) {
            throw new BusinessException(ResultCode.FORBIDDEN, "当前角色无权访问该接口");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
