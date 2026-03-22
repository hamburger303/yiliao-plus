package com.atguigu.java.ai.langchain4j.mq;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置
 * - chat.log.queue      : 对话日志异步落库
 * - knowledge.fanout    : 知识库更新事件广播（Fanout 交换机，支持多消费者）
 */
@Configuration
public class RabbitConfig {

    // -------- 对话日志队列 --------
    public static final String CHAT_LOG_QUEUE    = "chat.log.queue";
    public static final String CHAT_LOG_EXCHANGE = "chat.log.exchange";
    public static final String CHAT_LOG_KEY      = "chat.log";

    // -------- 知识库更新广播 --------
    public static final String KNOWLEDGE_FANOUT_EXCHANGE = "knowledge.fanout";
    public static final String KNOWLEDGE_UPDATE_QUEUE    = "knowledge.update.queue";

    @Bean
    public Queue chatLogQueue() {
        return QueueBuilder.durable(CHAT_LOG_QUEUE).build();
    }

    @Bean
    public DirectExchange chatLogExchange() {
        return new DirectExchange(CHAT_LOG_EXCHANGE);
    }

    @Bean
    public Binding chatLogBinding() {
        return BindingBuilder.bind(chatLogQueue()).to(chatLogExchange()).with(CHAT_LOG_KEY);
    }

    @Bean
    public FanoutExchange knowledgeFanoutExchange() {
        return new FanoutExchange(KNOWLEDGE_FANOUT_EXCHANGE);
    }

    @Bean
    public Queue knowledgeUpdateQueue() {
        return QueueBuilder.durable(KNOWLEDGE_UPDATE_QUEUE).build();
    }

    @Bean
    public Binding knowledgeUpdateBinding() {
        return BindingBuilder.bind(knowledgeUpdateQueue()).to(knowledgeFanoutExchange());
    }

    /** 使用 JSON 序列化消息体 */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
