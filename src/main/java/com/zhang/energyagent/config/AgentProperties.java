package com.zhang.energyagent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 配置外置：D9/D10 做 A/B 对比时只改 application-local.yml，不重新编译。
 * 对应 application.yml 中的 agent.* 配置项。
 */
@ConfigurationProperties(prefix = "agent")
public class AgentProperties {

    private String chunkStrategy = "fixed-512";
    private int topK = 4;
    private double similarityThreshold = 0.65;
    private boolean enableRerank = false;
    private String systemPrompt = "system-v1.txt";

    public String getChunkStrategy() { return chunkStrategy; }
    public void setChunkStrategy(String chunkStrategy) { this.chunkStrategy = chunkStrategy; }

    public int getTopK() { return topK; }
    public void setTopK(int topK) { this.topK = topK; }

    public double getSimilarityThreshold() { return similarityThreshold; }
    public void setSimilarityThreshold(double similarityThreshold) { this.similarityThreshold = similarityThreshold; }

    public boolean isEnableRerank() { return enableRerank; }
    public void setEnableRerank(boolean enableRerank) { this.enableRerank = enableRerank; }

    public String getSystemPrompt() { return systemPrompt; }
    public void setSystemPrompt(String systemPrompt) { this.systemPrompt = systemPrompt; }
}
