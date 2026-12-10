# 测试清单（D3 / D12 用）

| 测试 | 验证什么 | 对应 Day |
|---|---|---|
| `FixedLengthChunkingStrategyTest` | 切片数量、重叠、含表格的行不被拆断 | D3 |
| `BySectionChunkingStrategyTest` | 按 `##` 分节，表格整块保留 | D9 |
| `ToolParamValidatorTest` | 非法设备编号被拦截、合法编号放行 | D11 |
| `RetrievalSmokeTest` | 给定问题能命中 `expected_source` | D4 / D7 |
| `EvalRunner` | 读 `questions.jsonl` 跑全量，输出四个指标到 `data/eval/results/<round>.json` | D7 / D9 / D10 |

`EvalRunner` 放在 test 目录即可（`scripts/evaluate.bat` 通过 `mvn -Dtest=EvalRunner test` 调用），不必做成生产代码。

单测不只是质量保障：JD 里写的是"熟悉常用 Java 开源框架、有框架实际使用经验"，一个带 JUnit 测试的 Spring Boot 项目比"只有 Controller 的 demo"更像工程代码。
