package com.health.diagnosis.config;

import com.health.diagnosis.interceptor.AuditLogInterceptor;
import com.health.diagnosis.interceptor.RateLimitInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置。
 *
 * <p>JWT 认证已迁移至 Spring Security（SecurityConfig + JwtAuthenticationFilter），
 * 此处不再注册拦截器。保留 WebMvcConfigurer 以备后续扩展。</p>
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor rateLimitInterceptor;
    private final AuditLogInterceptor auditLogInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor).addPathPatterns("/api/**");
        registry.addInterceptor(auditLogInterceptor).addPathPatterns("/api/**");
    }
}
