package com.atguigu.java.ai.langchain4j.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 知识库更新消费者：接收广播事件，触发向量库重建/增量更新
 * 实际项目中可在此调用 RAG 重新 ingest 文档
 */
@Slf4j
@Component
public class KnowledgeUpdateConsumer {

    @RabbitListener(queues = RabbitConfig.KNOWLEDGE_UPDATE_QUEUE)
    public void handleKnowledgeUpdate(KnowledgeUpdateMessage message) {
        log.info("[MQ] 收到知识库更新事件: action={}, path={}, ts={}",
                message.getAction(), message.getDocumentPath(), message.getTimestamp());
        // TODO: 根据 action 类型（ADD/UPDATE/DELETE）触发对应的向量库更新逻辑
        // 例如：ragService.reloadDocument(message.getDocumentPath());
    }
}
