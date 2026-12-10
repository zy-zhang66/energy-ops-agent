# 架构与数据流

## 一次问答的生命周期

```mermaid
flowchart LR
    A[用户提问] --> B[AgentController /ask]
    B --> C[ChatClient]
    C --> D[MessageChatMemoryAdvisor<br/>注入会话历史]
    D --> E[QuestionAnswerAdvisor<br/>检索 + 重排 + 拼上下文]
    E --> F[VectorStore]
    C --> G[@Tool EnergyQueryTool<br/>设备能耗查询]
    G --> H[ToolParamValidator<br/>枚举校验]
    C --> I[LLM qwen-plus]
    I --> J[回答 + TraceLogger 记录]
```

## 组件与包的对应

| 包 | 职责 | 对应 JD 要求 |
|---|---|---|
| `ingestion/` | 解析 → 切片 → 向量化 → 入库 | RAG 系统搭建 |
| `retrieval/` | Top-K 检索、rerank、debug 接口 | RAG 调优 / 效果评测 |
| `agent/` | ChatClient 编排、Advisor 顺序、Prompt | Agent 架构核心组件 |
| `tools/` | Function Calling / MCP 工具、参数校验 | MCP、工具链集成 |
| `memory/` | 会话记忆（必须传 conversationId） | 长短期记忆 |
| `observability/` | 每步耗时、命中切片、Token 估算 | 性能调优 / 可观测 |
| `config/` | 配置外置，模型与参数不写死 | 工程规范 |

## 三个刻意的设计决策

**1. 用 Advisor 责任链，而不是手写 if-else 流程。**
`ChatClient` + `MessageChatMemoryAdvisor` + `QuestionAnswerAdvisor` 是 Spring AI 的核心抽象。面试时你能讲清"为什么记忆 Advisor 要排在 RAG Advisor 前面""工具调用是怎么被框架回调的"，比堆功能更能体现你懂架构。注意：Advisor 顺序错了会导致记忆不生效，这是一个现成的踩坑素材。

**2. 保留 `RetrievalDebugController`。**
输入一个问题，直接返回命中的 chunk、相似度分数、所用的切片策略。调优全靠它定位：答错时先看是"没检索到"还是"检索到了但模型没用"，这两类问题的解法完全不同。它也是 README 踩坑复盘里"定位手段"一栏的物证。

**3. Prompt 与评测结果都版本化。**
`resources/prompts/system-v1.txt` / `system-v2.txt`、`data/eval/results/baseline|v1|v2.json` 都在仓库里留存。目的不是好看，是让"我调优过"有据可查，并对应生产系统里 Prompt / Agent 版本管理与回归测试的概念。

## 请求失败时的兜底路径

- 检索无命中或分数低于阈值 → 明确回复"知识库中没有依据"，**不允许模型自行编造**
- 工具入参不在设备枚举内 → 校验拦截并返回可选设备列表，不执行查询
- 工具调用超时 → 降级为纯知识库回答，并在 trace 中标记 `degraded=true`
- 模型调用异常 → 统一异常返回，不把堆栈暴露给调用方

这四条是 D11 的实现目标，也是"失败处理"这个生产差距在 demo 里的最小映射。
