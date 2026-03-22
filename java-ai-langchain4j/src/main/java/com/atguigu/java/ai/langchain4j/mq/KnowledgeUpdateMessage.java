package com.atguigu.java.ai.langchain4j.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 知识库更新广播消息体 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeUpdateMessage implements Serializable {
    /** 文档路径或标识 */
    private String documentPath;
    /** 操作类型：ADD / UPDATE / DELETE */
    private String action;
    /** 触发时间戳 */
    private Long timestamp;
}
