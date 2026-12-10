package com.zhang.energyagent.ingestion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * D3/D4 的入库入口骨架。
 *
 * 已实现：读取 data/raw/*.md、按策略切片、打印统计（切片数 / 平均长度 / 表格片段数）。
 * TODO(D4)：把 chunks 转成 Spring AI Document 并 add 进 VectorStore。
 *          API 名称请对照锁定的 Spring AI 版本官方文档核对。
 * TODO(D3)：实现 BySectionChunkingStrategy（按 ## 切、表格整块不拆），与 fixed-512 做 A/B。
 */
public class IngestionRunner {

    private final ChunkingStrategy strategy;

    public IngestionRunner(ChunkingStrategy strategy) {
        this.strategy = strategy;
    }

    public List<ChunkingStrategy.Chunk> run(Path rawDir) throws IOException {
        List<ChunkingStrategy.Chunk> all = new ArrayList<>();
        try (Stream<Path> files = Files.list(rawDir)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".md")).sorted().toList()) {
                String docId = file.getFileName().toString();
                String content = Files.readString(file);
                all.addAll(strategy.split(docId, content));
            }
        }

        double avg = all.stream().mapToInt(c -> c.content().length()).average().orElse(0);
        long tableChunks = all.stream().filter(c -> c.content().contains("|")).count();
        System.out.printf("[ingest] strategy=%s files=%d chunks=%d avgLen=%.0f tableChunks=%d%n",
                strategy.getClass().getSimpleName(), all.size(), all.size(), avg, tableChunks);
        return all;
    }

    public static void main(String[] args) throws IOException {
        Path raw = Path.of("data/raw");
        new IngestionRunner(new FixedLengthChunkingStrategy()).run(raw);
    }
}
