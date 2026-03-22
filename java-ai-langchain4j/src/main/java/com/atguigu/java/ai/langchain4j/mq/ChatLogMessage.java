package com.atguigu.java.ai.langchain4j.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 对话日志 MQ 消息体 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatLogMessage implements Serializable {
    private Integer memoryId;
    private String userId;
    private String userMessage;
    private String aiResponse;
    private LocalDateTime createdAt;
    private Long costMs;
}
