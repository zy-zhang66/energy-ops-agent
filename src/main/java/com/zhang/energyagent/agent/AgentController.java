package com.zhang.energyagent.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * D1 目标：/chat 能通（证明模型、pom、配置都对了）。
 * D5 目标：/ask 挂上 QuestionAnswerAdvisor（RAG）与 MessageChatMemoryAdvisor（记忆），
 *          并用 defaultTools(...) 注册 EnergyQueryTool。
 *
 * 结构示例：Advisor 的注册顺序、conversationId 的传递方式请对照锁定版本官方文档核对。
 */
@RestController
public class AgentController {

    private final ChatClient chatClient;

    public AgentController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(defaultValue = "1号冷机额定功率是多少？") String message) {
        return chatClient.prompt().user(message).call().content();
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String message,
                      @RequestParam(defaultValue = "demo-session") String sessionId) {
        // TODO(D5): 挂 QuestionAnswerAdvisor + MessageChatMemoryAdvisor
        // TODO(D6): defaultTools(energyQueryTool)
        // TODO(D6): .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY, sessionId))
        return chatClient.prompt().user(message).call().content();
    }
}
