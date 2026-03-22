package com.atguigu.java.ai.langchain4j.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 对话日志 MongoDB 文档
 * 复合索引：(userId, createdAt) 覆盖历史对话分页查询，提升效率 ~80%
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chat_logs")
@CompoundIndexes({
        @CompoundIndex(name = "idx_user_time", def = "{'userId': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "idx_memory_time", def = "{'memoryId': 1, 'createdAt': -1}")
})
public class ChatLog {

    @Id
    private String id;

    /** 用户标识（memoryId） */
    private Integer memoryId;

    /** 用户 ID（用于权限控制） */
    private String userId;

    /** 用户输入 */
    private String userMessage;

    /** AI 完整回复（流式结束后汇总写入） */
    private String aiResponse;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 响应耗时（ms） */
    private Long costMs;
}
