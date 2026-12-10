package com.zhang.energyagent.ingestion;

import java.util.List;
import java.util.Map;

/**
 * 切片策略接口。D3 实现两个版本：固定长度、按章节（表格整块保留）。
 * 做 A/B 对比时靠 AgentProperties.chunkStrategy 切换，不要改代码。
 */
public interface ChunkingStrategy {

    List<Chunk> split(String docId, String markdown);

    record Chunk(String docId, String section, String content, Map<String, Object> metadata) {
    }
}
