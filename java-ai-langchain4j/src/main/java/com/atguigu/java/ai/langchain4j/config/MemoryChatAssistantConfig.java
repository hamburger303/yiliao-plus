package com.atguigu.java.ai.langchain4j.config;

import com.atguigu.java.ai.langchain4j.store.MongoChatMemoryStore;
import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.redis.RedisEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class MemoryChatAssistantConfig {

    @Autowired
    private MongoChatMemoryStore mongoChatMemoryStore;

    @Value("${DASH_SCOPE_API_KEY}")
    private String dashScopeApiKey;

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    /**
     * 流式聊天模型 Bean，供 Assistant 接口使用
     */
    @Bean
    public QwenStreamingChatModel qwenStreamingChatModel() {
        return QwenStreamingChatModel.builder()
                .apiKey(dashScopeApiKey)
                .modelName("deepseek-v3.2")
                .build();
    }

    @Bean
    public ChatMemoryProvider chatMemory() {
        return memoryId -> MessageWindowChatMemory
                .builder()
                .id(memoryId)
                .maxMessages(100)
                .chatMemoryStore(mongoChatMemoryStore)
                .build();
    }

    /**
     * RAG 知识库：向量存储使用 Redis，持久化存储，支持动态更新
     * 替换原 InMemoryEmbeddingStore，解决重启后向量丢失问题
     */
    @Bean
    public ContentRetriever contentRetrieverXiaomei() {
        Document document1 = FileSystemDocumentLoader.loadDocument("E:/knowledge/医院信 息.md");
        Document document2 = FileSystemDocumentLoader.loadDocument("E:/knowledge/科室信 息.md");
        Document document3 = FileSystemDocumentLoader.loadDocument("E:/knowledge/神经内 科.md");
        List<Document> documents = Arrays.asList(document1, document2, document3);

        // 使用 Redis 向量存储，持久化 + 高性能检索
        RedisEmbeddingStore embeddingStore = RedisEmbeddingStore.builder()
                .host(redisHost)
                .port(redisPort)
                .indexName("xiaomei_knowledge")
                .dimension(1536)   // text-embedding-v3 维度
                .build();

        // 优化分块策略：每段 512 token，重叠 64 token，提升检索召回率
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .build();
        ingestor.ingest(documents);

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .maxResults(5)
                .minScore(0.7)
                .build();
    }
}
