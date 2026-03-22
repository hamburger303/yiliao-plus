package com.atguigu.java.ai.langchain4j.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 对话事件 MQ 生产者
 * 解耦核心对话流程与日志落库、知识库更新等非核心业务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatEventProducer {

    private final RabbitTemplate rabbitTemplate;

    /** 发送对话日志到异步落库队列 */
    public void sendChatLog(ChatLogMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.CHAT_LOG_EXCHANGE,
                    RabbitConfig.CHAT_LOG_KEY,
                    message
            );
        } catch (Exception e) {
            log.error("[MQ] 发送对话日志失败, memoryId={}", message.getMemoryId(), e);
        }
    }

    /** 广播知识库更新事件（Fanout，所有订阅者均可收到） */
    public void broadcastKnowledgeUpdate(KnowledgeUpdateMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitConfig.KNOWLEDGE_FANOUT_EXCHANGE,
                    "",   // Fanout 不需要 routing key
                    message
            );
            log.info("[MQ] 知识库更新广播已发送, action={}, path={}", message.getAction(), message.getDocumentPath());
        } catch (Exception e) {
            log.error("[MQ] 知识库更新广播失败", e);
        }
    }
}
