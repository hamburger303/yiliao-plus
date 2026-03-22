package com.atguigu.java.ai.langchain4j.idempotent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.concurrent.TimeUnit;

/**
 * AOP 幂等切面
 * key = "idempotent:" + memoryId + ":" + SHA256(userMessage)
 * 相同 key 在 TTL 内重复请求直接返回 "请求处理中，请勿重复提交"
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    private final StringRedisTemplate redisTemplate;

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint pjp, Idempotent idempotent) throws Throwable {
        Object[] args = pjp.getArgs();
        // 约定第一个参数为 memoryId(int)，第二个为 userMessage(String)
        if (args.length < 2) {
            return pjp.proceed();
        }
        String memoryId = String.valueOf(args[0]);
        String message  = String.valueOf(args[1]);
        String key = "idempotent:" + memoryId + ":" + sha256(message);

        Boolean absent = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", idempotent.ttl(), TimeUnit.SECONDS);

        if (Boolean.FALSE.equals(absent)) {
            log.warn("[幂等] 重复请求被拦截, key={}", key);
            // 对于 SSE 接口直接返回 null 让 Controller 处理；
            // 若需要返回提示可在 Controller 层判断
            return null;
        }
        return pjp.proceed();
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).substring(0, 16); // 取前16位够用
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
}
