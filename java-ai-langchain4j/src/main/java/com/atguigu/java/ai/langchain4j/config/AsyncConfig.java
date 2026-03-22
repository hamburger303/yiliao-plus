package com.atguigu.java.ai.langchain4j.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 自定义线程池配置，用于大模型流式调用的异步处理
 * 避免占用 Tomcat 默认线程池，防止接口阻塞超时
 */
@Configuration
public class AsyncConfig {

    @Bean("aiStreamExecutor")
    public ThreadPoolExecutor aiStreamExecutor() {
        int coreSize = Runtime.getRuntime().availableProcessors() * 2;
        return new ThreadPoolExecutor(
                coreSize,
                coreSize * 4,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(500),
                r -> {
                    Thread t = new Thread(r, "ai-stream-" + r.hashCode());
                    t.setDaemon(true);
                    return t;
                },
                // 队列满时由调用方线程执行，降级处理
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }
}
