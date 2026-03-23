package com.example.donkey.dto.agent;

import com.example.donkey.domain.entity.Rule;
import lombok.Data;

/**
 * 规则配置助手请求
 */
@Data
public class RuleDraftAssistRequest {
    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 自然语言描述的需求
     * 例如："我希望只在驴子在栏杆上方活动且持续10秒以上时才触发告警"
     */
    private String naturalLanguageRequirement;

    /**
     * 当前规则（用于增量调整）
     */
    private Rule currentRule;

    /**
     * 是否需要冲突检测
     */
    private Boolean needConflictCheck = true;
}
