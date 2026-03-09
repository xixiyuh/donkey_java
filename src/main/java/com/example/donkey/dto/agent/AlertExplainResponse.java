package com.example.donkey.dto.agent;

import lombok.Data;

import java.util.List;

@Data
public class AlertExplainResponse {
    private String reasonCode;
    private String explanation;
    private List<String> handlingSuggestions;
    private List<String> ruleOptimizationHints;
    private boolean optimizationRecommended;
}
