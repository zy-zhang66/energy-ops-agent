package com.zhang.energyagent.retrieval;

import com.zhang.energyagent.config.AgentProperties;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 调优的「定位工具」，别省。
 * 答错时先用它看命中的 chunk 和分数：是「没检索到」还是「检索到了但模型没用」，
 * 这两类问题的解法完全不同。README 踩坑复盘的「定位手段」一栏就靠它。
 *
 * 注意：SearchRequest 的构造方式在 Spring AI 1.x 小版本间有差异，
 * 若编译报错请对照锁定版本的官方文档调整（结构不变）。
 */
@RestController
public class RetrievalDebugController {

    private final VectorStore vectorStore;
    private final AgentProperties props;

    public RetrievalDebugController(VectorStore vectorStore, AgentProperties props) {
        this.vectorStore = vectorStore;
        this.props = props;
    }

    @GetMapping("/debug/retrieve")
    public List<Map<String, Object>> retrieve(@RequestParam String q) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(q)
                        .topK(props.getTopK())
                        .similarityThreshold(props.getSimilarityThreshold())
                        .build());

        return docs.stream()
                .map(d -> Map.<String, Object>of(
                        "score", String.valueOf(d.getScore()),
                        "source", String.valueOf(d.getMetadata().get("source")),
                        "content", d.getText()))
                .toList();
    }
}
