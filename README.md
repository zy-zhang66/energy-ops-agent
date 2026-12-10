# energy-ops-agent

面向**设备 / 能耗运维问答**场景的最小可验证 Agent（纯 Java 栈）。目标是完整呈现一个 Agent 应用从搭建、调优、踩坑到生产差距分析的全过程。

> 这是一个 demo，且不伪装成生产系统。差距全部写在 [Gap to Production](docs/gap-to-production.md) 里——主动讲清楚差距，比假装成品更有价值。

## 技术栈（已锁定）

| 项 | 选择 | 理由 |
|---|---|---|
| 语言 / 框架 | Java 21 + Spring Boot 3.5.x | 匹配企业存量 Java 技术栈；虚拟线程可用于并发优化 |
| AI 框架 | Spring AI 1.0.9 / 1.1.8（BOM 锁版本） | MCP 一等公民、ChatClient + Advisor 责任链、原生 Micrometer；为"存量 Spring 系统嵌 AI"设计 |
| 模型 | 阿里百炼 DashScope `qwen-plus` + `text-embedding-v3` | chat 与 embedding 同一家、国内直连、成本低 |
| 向量库 | `SimpleVectorStore` 起步 → PGVector 可选 | 零依赖先跑通；Docker 没装就跳过，不影响交付 |
| 工具 / 记忆 | `@Tool` + `MessageChatMemoryAdvisor` | 支持工具链集成 / 长短期记忆 |

**避坑**：Spring AI 的 starter artifactId 在 1.0 前后改过名（现为 `spring-ai-starter-model-*` / `spring-ai-starter-vector-store-*`）。`pom.xml` 里已按 1.0.x 命名给出，建议照锁定 BOM 版本的官方文档核对一遍，别抄老博客。不要上 2.x（基于 Boot 4 / Jackson 3）。备选是 LangChain4j 1.10.x（`@AiService` 更快），但两个框架不要混用。

## 快速开始

```bash
cp .env.example .env                      # 填入 DASHSCOPE_API_KEY
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
mvn spring-boot:run
curl "http://localhost:8080/chat?message=1号冷机额定功率是多少"
```

阿里云百炼提供 OpenAI 兼容端点，所以 `application.yml` 用 `spring.ai.openai.base-url` 指过去，chat 与 embedding 共用一个 starter 配置。若该端点在你账号下不支持 embedding，两个退路：改用 Spring AI Alibaba 的 dashscope starter，或用 Ollama 本地 embedding 模型。**别把 DeepSeek 当唯一供应商** —— 它不提供 embedding API。

## 目录说明

| 目录 | 内容 | 实施阶段 |
|---|---|---|
| `data/raw/` | 脱敏自造语料：设备手册 / 能耗报表 / 告警工单 | D2 |
| `data/processed/` | 切片产物（带 metadata），不入库 | D3 |
| `data/eval/` | `questions.jsonl` 评测集 + 三轮跑分结果 | D7 / D9 / D10 |
| `ingestion/` | 文档解析、两种切片策略、入库 runner | D3–D4 |
| `retrieval/` | 检索、重排、**debug 接口（打印命中切片）** | D4 / D10 |
| `agent/` | 编排与 `/ask` 接口 | D5 |
| `tools/` | `@Tool` 设备能耗查询 + 参数校验 | D6 / D11 |
| `memory/` | 会话记忆配置（记得传会话 ID） | D6 |
| `observability/` | 全链路 trace 日志、Token 成本估算 | D12 |
| `docs/` | 架构、评测口径、生产差距、项目讲解要点 | D8 / D13 / D14 |
| `src/test/` | 切片、检索、工具参数校验单测 + EvalRunner | D3 / D12 |

`RetrievalDebugController` 别省：它是"我怎么定位到这个坑"的物证。`data/eval/results/` 里留三轮 json，是"调优过"和"跑通过"的唯一分界。

## 评测结果（待调优后填入）

| 轮次 | 改动 | 检索命中率 | 答案正确率 | 拒答正确率 | 工具调用准确率 |
|---|---|---|---|---|---|
| baseline (D7) | 固定 512 切片 + TopK | 待填 | 待填 | 待填 | 待填 |
| v1 (D9) | 按章节切片 + 表格单独处理 | 待填 | 待填 | 待填 | 待填 |
| v2 (D10) | 加 rerank + prompt 调整 + 拒答阈值 | 待填 | 待填 | 待填 | 待填 |

口径与评分方法见 [docs/evaluation.md](docs/evaluation.md)。数字可以不好看，但**必须有前后变化**，并且能说清为什么变。

## 踩坑复盘（模板，D11 填）

每条按这六格写，写 2–3 条即可：

| 现象 | 怎么发现 | 定位手段 | 根因 | 改法 | 前后数字 |
|---|---|---|---|---|---|
| 示例：表格类问题一直答错 | 评测集里 `table_numeric` 全错 | debug 接口打印命中切片 | 固定长度切片把表头和数据切散了 | 表格整块保留 + 按章节切 | 该类 20% → 85% |
| 示例：查错设备 | `tool_call` 用例返回别的机组 | 打印工具入参日志 | 模型把设备编号编造出来了 | 设备 ID 改枚举 + 参数校验 | 工具准确率 60% → 95% |
| （你的坑） | | | | | |

踩坑细节是复盘中价值最高的部分——它记录了问题是怎么被定位和解决的。

## Gap to Production

1. 真实文档是扫描件 / 图纸 / 带权限的报表，需要 OCR、表格结构还原、租户级权限隔离；我现在只有干净 Markdown。
2. 延迟、Token 成本、并发：需要超时重试、缓存、限流、模型路由与成本看板；我现在是单机串行。
3. 全链路可观测与失败降级：每一步 trace、工具超时兜底、检索无结果时不硬编；我只做了基础日志。
4. 评测与迭代闭环：需要线上 bad case 回流、回归集、Prompt / Agent 版本管理与灰度回滚；我只有离线 30 条。
5. 安全：Prompt 注入、越权工具调用、数据外泄防护；demo 未涉及。

逐条差距与补齐方案见 [docs/gap-to-production.md](docs/gap-to-production.md)。

## 合规与安全

- `data/raw/` 全部**脱敏自造**，不使用真实项目名与客户信息。
- `.env` 与 `application-local.yml` 已进 `.gitignore`；API Key 绝不写死、绝不提交。
- `data/processed/` 与评测结果中的样例数据不得包含真实数据。

## 关于 `src/main/java` 下的代码

这里提供的是**结构示例与关键接口**，不是一次写全的可运行实现。Spring AI 的 Advisor / VectorStore API 在不同 1.x 小版本间有差异，请对照锁定的版本官方文档微调类名与配置。D1 的目标只有一个：**项目能启动、能对话**。其余按 [实施清单](两周任务清单.md) 逐天补齐。
