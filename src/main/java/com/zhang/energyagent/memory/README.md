# memory/ 目录（D6 用）

这里放会话记忆配置：`MessageWindowChatMemory` / `ChatMemoryProvider` 之类的 Bean，以及 `conversationId` 的传递约定。

**最常见的两个坑（现成的面试素材）**：

1. 不传 `conversationId`（Spring AI 里是 `CHAT_MEMORY_CONVERSATION_ID_KEY`），记忆 Advisor 拿不到会话标识，表现就是"多轮对话记不住上一句"。
2. Advisor 顺序错了：记忆 Advisor 要在 RAG Advisor 之前，否则注入历史与拼上下文的时机会乱。

验证方式：`data/eval/questions.jsonl` 里的 `Q08`（multi_turn，"它呢？"）。这条过了，才算 D6 完成。

生产差距：现在是内存版，重启即丢；生产换 Redis / DB 持久化，并按用户维度做隔离。写进 `docs/gap-to-production.md` 第 3/4 条。
