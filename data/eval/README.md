# 评测集字段速查

`questions.jsonl` 每行一条 JSON。**三轮评测用同一份文件，中途不改题**（要改就另存 `questions-v2.jsonl` 并在 `evaluation.md` 注明）。

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | string | 唯一编号，如 `Q01` |
| `type` | enum | `fact` / `cross_doc` / `table_numeric` / `tool_call` / `unanswerable` / `multi_turn` |
| `question` | string | 用户问题 |
| `expected_answer` | string | 标准答案；`unanswerable` 固定为 `"知识库中没有依据"` |
| `expected_source` | string | 期望命中的文档片段，用于单独算检索命中率 |
| `requires_tool` | bool | 是否必须触发工具调用 |
| `prev_question` | string | 仅 `multi_turn` 用，第一轮问题 |
| `notes` | string | 备注：考点、易错原因、bad case 记录 |

目标 20–30 条，类型占比见 [docs/evaluation.md](../../docs/evaluation.md)。当前文件是 **8 条示例**，D7 之前按同样格式补足，并把问题对齐到你 D2 造的语料。

结果文件放 `results/`：`baseline.json` / `v1.json` / `v2.json`，字段自定但必须包含四个指标与 bad case 列表。
