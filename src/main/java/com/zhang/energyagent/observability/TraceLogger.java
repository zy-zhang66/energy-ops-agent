package com.zhang.energyagent.observability;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * D12：把一次问答拆成可观测的几步，记录耗时、命中来源、Token 估算、是否降级。
 * 生产差距第 3 条在 demo 里的最小映射；面试可讲「没有 trace 就分不清是检索错还是模型错」。
 */
@Component
public class TraceLogger {

    private static final Logger log = LoggerFactory.getLogger(TraceLogger.class);

    public void step(String traceId, String step, long costMs, String detail) {
        log.info("[trace] id={} step={} costMs={} detail={}", traceId, step, costMs, detail);
    }

    public void degraded(String traceId, String reason) {
        log.warn("[trace] id={} degraded=true reason={}", traceId, reason);
    }

    public void tokenEstimate(String traceId, int promptTokens, int completionTokens) {
        log.info("[trace] id={} promptTokens={} completionTokens={}",
                traceId, promptTokens, completionTokens);
    }
}
