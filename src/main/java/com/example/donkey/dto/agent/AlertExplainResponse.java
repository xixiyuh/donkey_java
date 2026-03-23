package com.example.donkey.dto.agent;

import lombok.Data;

import java.util.List;

/**
 * 告警解释响应
 */
@Data
public class AlertExplainResponse {
    /**
     * 触发原因解释
     */
    private String triggerReasonExplanation;

    /**
     * 关键因素分析
     */
    private List<KeyFactor> keyFactors;

    /**
     * 处置建议
     */
    private List<ActionAdvice> actionAdvices;

    /**
     * 严重程度评估
     */
    private String severityLevel; // "低" | "中" | "高"

    /**
     * 规则优化建议
     */
    private String ruleOptimizationSuggestion;

    @Data
    public static class KeyFactor {
        private String factorName;
        private String actualValue;
        private String thresholdValue;
        private String impact; // "关键触发因素" | "辅助因素"
    }

    @Data
    public static class ActionAdvice {
        private Integer priority; // 1-5
        private String action;
        private String reason;
    }
}
