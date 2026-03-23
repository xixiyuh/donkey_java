package com.example.donkey.dto.agent;

import com.example.donkey.domain.entity.Rule;
import lombok.Data;

import java.util.List;

/**
 * 规则配置助手响应
 */
@Data
public class RuleDraftAssistResponse {
    /**
     * AI 生成的规则草案
     */
    private Rule suggestedRule;

    /**
     * AI 的解释说明
     */
    private String explanation;

    /**
     * 参数建议列表
     */
    private List<ParameterSuggestion> parameterSuggestions;

    /**
     * 冲突检测结果
     */
    private List<ConflictWarning> conflictWarnings;

    /**
     * 是否建议应用
     */
    private Boolean recommendApply;

    @Data
    public static class ParameterSuggestion {
        private String parameterName;
        private Object suggestedValue;
        private String reason;
    }

    @Data
    public static class ConflictWarning {
        private String warningType; // "过于严格" | "过于宽松" | "逻辑矛盾"
        private String description;
        private String suggestion;
    }
}
