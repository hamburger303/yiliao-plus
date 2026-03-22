package com.atguigu.java.ai.langchain4j.controller;

import com.atguigu.java.ai.langchain4j.Bean.ChatForm;
import com.atguigu.java.ai.langchain4j.assistant.Assistant;
import com.atguigu.java.ai.langchain4j.idempotent.Idempotent;
import com.atguigu.java.ai.langchain4j.mq.ChatEventProducer;
import com.atguigu.java.ai.langchain4j.mq.ChatLogMessage;
import com.atguigu.java.ai.langchain4j.quota.DailyQuota;
import com.atguigu.java.ai.langchain4j.ratelimit.RateLimit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/xiaomei")
@Tag(name = "小美")
@RequiredArgsConstructor
public class XiaoMeiController {

    private final Assistant assistant;
    private final ChatEventProducer chatEventProducer;

    @Qualifier("aiStreamExecutor")
    private final ThreadPoolExecutor aiStreamExecutor;

    /**
     * 流式对话接口
     * - @RateLimit      : Redis 令牌桶，每 IP 每秒 5 次，防恶意高频
     * - @Idempotent     : AOP + Redis，10s 内相同请求去重，防重复计费
     * - @DailyQuota     : 普通用户单日最多 50 次对话
     * - MQ 异步落库     : 流式结束后通过 RabbitMQ 异步写入 MongoDB，不阻塞主流程
     */
    @PostMapping(value = "/chat", produces = "text/event-stream;charset=UTF-8")
    @Operation(summary = "流式对话")
    @RateLimit(capacity = 10, refillTokensPerSecond = 5)
    @Idempotent(ttl = 10)
    @DailyQuota(maxCount = 50)
    public SseEmitter xiaomei(@RequestBody ChatForm chatForm) {
        SseEmitter emitter = new SseEmitter(3 * 60 * 1000L);
        long startMs = System.currentTimeMillis();
        StringBuilder responseBuffer = new StringBuilder();

        aiStreamExecutor.submit(() -> {
            try {
                assistant.chat(chatForm.getMemoryId(), chatForm.getMessage())
                        .onPartialResponse(token -> {
                            try {
                                responseBuffer.append(token);
                                emitter.send(SseEmitter.event().data(token));
                            } catch (Exception e) {
                                emitter.completeWithError(e);
                            }
                        })
                        .onCompleteResponse(resp -> {
                            emitter.complete();
                            // 流式结束后异步发送日志到 MQ，不阻塞响应
                            chatEventProducer.sendChatLog(ChatLogMessage.builder()
                                    .memoryId(chatForm.getMemoryId())
                                    .userId(String.valueOf(chatForm.getMemoryId()))
                                    .userMessage(chatForm.getMessage())
                                    .aiResponse(responseBuffer.toString())
                                    .createdAt(LocalDateTime.now())
                                    .costMs(System.currentTimeMillis() - startMs)
                                    .build());
                        })
                        .onError(emitter::completeWithError)
                        .start();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }
}
