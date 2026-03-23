package com.example.donkey.dto.agent;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 告警解释响应
 */
@Data
@NoArgsConstructor
public class AlertExplainResponse {
    /**
     * 触发原因解释
     */
    private String triggerReasonExplanation;

    /**
     * 关键因素分析
     */
    private List<KeyFactor> keyFactors;
