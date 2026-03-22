package com.atguigu.java.ai.langchain4j.idempotent;

import java.lang.annotation.*;

/**
 * 幂等注解：基于 Redis 防止网络波动导致的重复请求
 * key = 用户ID + 消息内容摘要，TTL 内相同请求直接返回缓存结果
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    /** Redis key 过期时间（秒），默认 10s */
    int ttl() default 10;
}
