package com.atguigu.java.ai.langchain4j.quota;

import java.lang.annotation.*;

/**
 * 单日对话次数限制注解
 * 普通用户每日最多 maxCount 次对话，VIP 用户不受限
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DailyQuota {
    /** 普通用户每日最大对话次数 */
    int maxCount() default 50;
}
