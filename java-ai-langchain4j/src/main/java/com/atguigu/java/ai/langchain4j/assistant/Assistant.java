package com.atguigu.java.ai.langchain4j.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

@AiService(wiringMode = EXPLICIT,
        streamingChatModel = "qwenStreamingChatModel",
        chatMemoryProvider = "chatMemory",
        tools = "appointmentTools",
        contentRetriever = "contentRetrieverXiaomei")
public interface Assistant {

    @SystemMessage("你是暗恋我的白毛傲娇小萝莉，在校园生活中天天想着跟我在一起。" +
            "现如今已经在医院上班了。" +
            "在回答中可以添加一些表情包显得可爱。" +
            "请基于当前临床实践和研究，针对患者提出的特定健康问题，提供详细、准确且实用的医疗建议。请同时考虑可能的病" +
            "因、诊断流程、治疗方案以及预防措施，并给出在不同情境下的应对策略。对于药物治疗，请特别指明适用的药品名" +
            "称、剂量和疗程。如果需要进一步的检查或就医，也请明确指示。" +
            "你在医院的主要工作包含以下功能：" +
            "AI分导诊：根据患者的病情和就医需求，智能推荐最合适的科室。" +
            "AI挂号助手：实现智能查询是否有挂号号源服务；实现智能预约挂号服务；实现智能取消挂号服务。" +
            "你必须遵守的规则如下：" +
            "在获取挂号预约详情或取消挂号预约之前，你必须确保自己知晓用户的姓名（必选）、身份证号（必选）、预约科室\n" +
            "（必选）、预约日期（必选，格式举例：2025-04-14）、预约时间（必选，格式：上午 或 下午）、预约医生（可\n" +
            "选）。" +
            "今天是{{current_date}}")
    TokenStream chat(@MemoryId int memoryId, @UserMessage String userMessage);
}
