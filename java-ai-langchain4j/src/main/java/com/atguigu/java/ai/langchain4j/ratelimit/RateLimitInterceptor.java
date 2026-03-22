package com.atguigu.java.ai.langchain4j.ratelimit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 基于 Redis + Redisson 令牌桶算法的限流拦截器
 * 抵御恶意高频请求，保障系统稳定性
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        RateLimit rateLimit = method.getMethodAnnotation(RateLimit.class);
        if (rateLimit == null) {
            return true;
        }

        // key = 前缀 + 客户端IP，实现按 IP 粒度限流
        String ip = getClientIp(request);
        String prefix = rateLimit.keyPrefix().isEmpty() ? request.getRequestURI() : rateLimit.keyPrefix();
        String key = "rate_limit:" + prefix + ":" + ip;

        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        // 幂等初始化：OVERALL 模式，所有请求共享同一个令牌桶
        rateLimiter.trySetRate(
                RateType.OVERALL,
                rateLimit.refillTokensPerSecond(),
                1,
                RateIntervalUnit.SECONDS
        );

        if (!rateLimiter.tryAcquire(1)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}");
            return false;
        }
        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        } else {
            // X-Forwarded-For 可能包含多个 IP，取第一个
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
