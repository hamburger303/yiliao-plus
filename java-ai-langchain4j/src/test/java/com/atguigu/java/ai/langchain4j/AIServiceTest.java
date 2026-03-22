package com.atguigu.java.ai.langchain4j;

import com.atguigu.java.ai.langchain4j.assistant.Assistant;
import dev.langchain4j.community.model.dashscope.QwenChatModel;

import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;



@SpringBootTest
public class AIServiceTest {

    @Autowired
    private Assistant assistant;

    @Test
    public void testDashScopeQwen() {
        String answer = assistant.chat(2,"明天是几号，有什么活动，我想跟你出去玩");
        System.out.println(answer);
    }
}
