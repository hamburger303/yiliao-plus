package com.atguigu.java.ai.langchain4j.quota;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.time.LocalDate;

/**
 * 单日对话次数限制切面
 * key = "quota:daily:" + memoryId + ":" + 日期
 * 普通用户超出 maxCount 后返回 429，VIP 用户（key 含 "vip:" 前缀）不受限
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DailyQuotaAspect {

    private final StringRedisTemplate redisTemplate;

    @Around("@annotation(dailyQuota)")
    public Object around(ProceedingJoinPoint pjp, DailyQuota dailyQuota) throws Throwable {
        Object[] args = pjp.getArgs();
        if (args.length == 0) return pjp.proceed();

        String memoryId = String.valueOf(args[0]);
        // VIP 用户约定 memoryId 以负数表示，跳过限制
        if (memoryId.startsWith("-")) {
            return pjp.proceed();
        }

        String today = LocalDate.now().toString();
        String key   = "quota:daily:" + memoryId + ":" + today;

        Long count = redisTemplate.opsForValue().increment(key);
        if (count == 1) {
            // 首次写入，设置到当天结束过期
            redisTemplate.expire(key, Duration.ofDays(1));
        }

        if (count > dailyQuota.maxCount()) {
            log.warn("[配额] 用户 {} 今日对话次数已达上限 {}", memoryId, dailyQuota.maxCount());
            // 通过 Response 返回 429
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletResponse response = attrs.getResponse();
                if (response != null) {
                    response.setStatus(429);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                            "{\"code\":429,\"message\":\"今日对话次数已达上限，请明天再来 😊\"}");
                    return null;
                }
            }
        }
        return pjp.proceed();
    }
}
