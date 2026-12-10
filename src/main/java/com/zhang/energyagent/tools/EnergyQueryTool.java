package com.zhang.energyagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 设备能耗查询工具。D6 实现，D11 补参数校验。
 *
 * 若编译报找不到 @Tool，请核对 org.springframework.ai.tool.annotation.Tool
 * 在你锁定的 Spring AI 版本中的包名/名称（1.0 前后有过调整）。
 *
 * 面试要点：模型会「编造」设备编号，所以工具入参必须做枚举白名单校验，
 * 这是 tool_call 类用例从 60% 提到 95% 的那个改动。
 */
@Component
public class EnergyQueryTool {

    private static final Set<String> DEVICE_IDS = Set.of("CH-01", "CH-02", "CH-03");

    @Tool(description = "查询指定机组在指定日期的能耗数据。deviceId 必须是 CH-01 / CH-02 / CH-03 之一")
    public String queryEnergy(String deviceId, String date) {
        if (!DEVICE_IDS.contains(deviceId)) {
            return "无效设备编号，可选值：" + DEVICE_IDS;
        }
        // TODO(D6): 对接模拟的能耗查询 REST 接口 / 内存数据表
        // TODO(D11): 超时降级由调用方处理，这里只返回数据或明确的失败原因
        return String.format("{\"deviceId\":\"%s\",\"date\":\"%s\",\"energyKwh\":0,\"source\":\"mock\"}",
                deviceId, date);
    }
}
