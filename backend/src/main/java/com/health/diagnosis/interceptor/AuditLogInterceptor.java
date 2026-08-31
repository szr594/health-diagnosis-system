package com.health.diagnosis.interceptor;

import com.health.diagnosis.common.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * 对状态变更请求记录不含请求体的结构化审计事件。
 */
@Component
public class AuditLogInterceptor implements HandlerInterceptor {

    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");
    private static final String START_ATTRIBUTE = AuditLogInterceptor.class.getName() + ".start";
    private static final Set<String> MUTATING_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_ATTRIBUTE, System.nanoTime());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (!MUTATING_METHODS.contains(request.getMethod())) {
            return;
        }
        Object started = request.getAttribute(START_ATTRIBUTE);
        long durationMs = started instanceof Long
                ? (System.nanoTime() - (Long) started) / 1_000_000L
                : -1L;
        AUDIT.info("action={} path={} status={} userId={} role={} remote={} durationMs={} outcome={}",
                request.getMethod(), request.getRequestURI(), response.getStatus(),
                UserContext.getUserId(), UserContext.getRole(), request.getRemoteAddr(), durationMs,
                ex == null ? "completed" : "failed");
    }
}
