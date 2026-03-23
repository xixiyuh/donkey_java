package com.example.donkey.dto.agent;

import com.example.donkey.domain.entity.MatingEventEffective;
import com.example.donkey.domain.entity.Rule;
import lombok.Data;

import java.util.List;

/**
 * 告警解释请求
 */
@Data
public class AlertExplainRequest {
    /**
     * 有效事件
     */
    private MatingEventEffective effectiveEvent;

    /**
     * 关联的规则
     */
    private Rule appliedRule;

    /**
     * 最近的相似事件列表（用于上下文分析）
     */
    private List<MatingEventEffective> recentSimilarEvents;

    /**
     * 是否需要处置建议
     */
    private Boolean needActionAdvice = true;
}
