package com.example.donkey.service.agent;

import com.example.donkey.dto.agent.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Agent 主控编排服务
 * 负责协调规则配置助手和告警解释助手，形成闭环优化
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentOrchestratorService {

    private final RuleAssistAgentService ruleAssistAgent;
    private final AlertExplainAgentService alertExplainAgent;

    /**
     * 规则配置辅助（对外接口）
     */
    public RuleDraftAssistResponse assistRuleDraft(RuleDraftAssistRequest request) {
        log.info("主控编排: 规则配置辅助请求 deviceId={}", request.getDeviceId());
        return ruleAssistAgent.assistRuleDraft(request);
    }

    /**
     * 告警解释（对外接口）
     */
    public AlertExplainResponse explainAlert(AlertExplainRequest request) {
        log.info("主控编排: 告警解释请求 eventId={}", request.getEffectiveEvent().getId());
        return alertExplainAgent.explainAlert(request);
    }

    /**
     * 闭环优化：基于告警解释结果自动生成规则优化建议
     */
    public RuleDraftAssistResponse autoOptimizeRule(AlertExplainRequest explainRequest) {
        log.info("主控编排: 启动闭环优化流程");

        // 1. 先解释告警
        AlertExplainResponse explainResponse = alertExplainAgent.explainAlert(explainRequest);

        // 2. 根据解释结果生成规则优化需求
        RuleDraftAssistRequest draftRequest = new RuleDraftAssistRequest();
        draftRequest.setDeviceId(explainRequest.getEffectiveEvent().getDeviceId());
        draftRequest.setCurrentRule(explainRequest.getAppliedRule());

        // 将告警解释转化为自然语言需求
        String nlRequirement = convertExplainToRequirement(explainResponse);
        draftRequest.setNaturalLanguageRequirement(nlRequirement);
        draftRequest.setNeedConflictCheck(true);

        // 3. 生成优化后的规则草案
        RuleDraftAssistResponse draftResponse = ruleAssistAgent.assistRuleDraft(draftRequest);

        log.info("主控编排: 闭环优化完成，生成新规则草案");
        return draftResponse;
    }

    /**
     * 将告警解释结果转换为规则优化需求
     */
    private String convertExplainToRequirement(AlertExplainResponse explainResponse) {
        String optimization = explainResponse.getRuleOptimizationSuggestion();

        if (optimization.contains("提高检测阈值")) {
            return "减少误报，提高10秒和60秒的帧数阈值";
        } else if (optimization.contains("降低阈值")) {
            return "提高灵敏度，降低检测阈值";
        } else {
            return "保持当前规则配置";
        }
    }
}
