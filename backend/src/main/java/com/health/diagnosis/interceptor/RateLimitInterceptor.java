package com.health.diagnosis.interceptor;

import com.health.diagnosis.common.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Clock;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 单实例固定窗口限流。生产多实例部署应迁移到 API 网关或 Redis。
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final long WINDOW_MILLIS = 60_000L;
    private static final Set<String> AUTH_PATHS = Set.of("/api/user/login", "/api/user/register");
    private static final String AI_PATH = "/api/medical/ai/pre-diagnosis";

    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();
    private final Clock clock = Clock.systemUTC();

    @Value("${health.security.rate-limit-enabled:true}")
    private boolean enabled;

    @Value("${health.security.auth-requests-per-minute:10}")
    private int authLimit;

    @Value("${health.security.ai-requests-per-minute:20}")
    private int aiLimit;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!enabled || !"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        int limit;
        String group;
        if (AUTH_PATHS.contains(path)) {
            limit = authLimit;
            group = "auth";
        } else if (AI_PATH.equals(path)) {
            limit = aiLimit;
            group = "ai";
        } else {
            return true;
        }

        long now = clock.millis();
        String key = request.getRemoteAddr() + ':' + group;
        WindowCounter counter = counters.computeIfAbsent(key, ignored -> new WindowCounter(now));
        if (!counter.tryAcquire(now, limit)) {
            response.setHeader("Retry-After", "60");
            throw new BizException(429, "请求过于频繁，请稍后重试");
        }

        if (counters.size() > 10_000) {
            counters.entrySet().removeIf(entry -> now - entry.getValue().windowStartedAt > WINDOW_MILLIS * 2);
        }
        return true;
    }

    private static final class WindowCounter {
        private long windowStartedAt;
        private int count;

        private WindowCounter(long windowStartedAt) {
            this.windowStartedAt = windowStartedAt;
        }

        private synchronized boolean tryAcquire(long now, int limit) {
            if (now - windowStartedAt >= WINDOW_MILLIS) {
                windowStartedAt = now;
                count = 0;
            }
            count++;
            return count <= limit;
        }
    }
}
