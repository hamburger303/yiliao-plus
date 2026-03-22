package com.atguigu.java.ai.langchain4j.mq;

import com.atguigu.java.ai.langchain4j.entity.ChatLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

/**
 * 对话日志消费者：异步将大文本对话记录写入 MongoDB
 * 与主接口完全解耦，避免大文本写入阻塞响应
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatLogConsumer {

    private final MongoTemplate mongoTemplate;

    @RabbitListener(queues = RabbitConfig.CHAT_LOG_QUEUE)
    public void handleChatLog(ChatLogMessage message) {
        try {
            ChatLog chatLog = ChatLog.builder()
                    .memoryId(message.getMemoryId())
                    .userId(message.getUserId())
                    .userMessage(message.getUserMessage())
                    .aiResponse(message.getAiResponse())
                    .createdAt(message.getCreatedAt())
                    .costMs(message.getCostMs())
                    .build();
            mongoTemplate.insert(chatLog);
            log.debug("[MQ] 对话日志落库成功, memoryId={}", message.getMemoryId());
        } catch (Exception e) {
            log.error("[MQ] 对话日志落库失败, memoryId={}", message.getMemoryId(), e);
            // 抛出异常触发 RabbitMQ 重试/死信队列
            throw new RuntimeException(e);
        }
    }
}
