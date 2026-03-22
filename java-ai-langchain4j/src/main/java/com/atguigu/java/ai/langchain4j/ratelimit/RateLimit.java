package com.atguigu.java.ai.langchain4j.ratelimit;

import java.lang.annotation.*;

/**
 * 令牌桶限流注解，标注在 Controller 方法上
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /** 令牌桶容量（最大突发请求数） */
    long capacity() default 10;

    /** 每秒补充令牌数 */
    long refillTokensPerSecond() default 5;

    /** 限流 key 前缀，默认取请求 URI */
    String keyPrefix() default "";
}
