package com.zhang.energyagent.ingestion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * baseline 用的固定长度切片（512 字符，带少量重叠）。
 * 它的存在是为了「有东西可以对比」：D9 用 BySectionChunkingStrategy 替换后，
 * table_numeric 类问题的命中率变化就是 README 里的第一个数字。
 *
 * 纯 Java 实现，不依赖任何框架 API，可直接编译和单测。
 */
public class FixedLengthChunkingStrategy implements ChunkingStrategy {

    private final int chunkSize;
    private final int overlap;

    public FixedLengthChunkingStrategy(int chunkSize, int overlap) {
        this.chunkSize = chunkSize;
        this.overlap = overlap;
    }

    public FixedLengthChunkingStrategy() {
        this(512, 64);
    }

    @Override
    public List<Chunk> split(String docId, String markdown) {
        List<Chunk> chunks = new ArrayList<>();
        String section = "unknown";
        StringBuilder current = new StringBuilder();

        for (String line : markdown.split("\\R")) {
            if (line.startsWith("## ")) {
                section = line.substring(3).trim();
            }
            current.append(line).append('\n');
            if (current.length() >= chunkSize) {
                chunks.add(build(docId, section, current.toString(), chunks.size()));
                String tail = current.substring(Math.max(0, current.length() - overlap));
                current = new StringBuilder(tail);
            }
        }
        if (!current.toString().isBlank()) {
            chunks.add(build(docId, section, current.toString(), chunks.size()));
        }
        return chunks;
    }

    private Chunk build(String docId, String section, String content, int index) {
        Map<String, Object> meta = new HashMap<>();
        meta.put("strategy", "fixed-" + chunkSize);
        meta.put("chunk_index", index);
        meta.put("source", docId + "#" + section);
        return new Chunk(docId, section, content, meta);
    }
}
