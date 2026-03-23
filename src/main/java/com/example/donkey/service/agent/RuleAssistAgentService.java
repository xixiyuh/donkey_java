package com.example.donkey.service.agent;

import com.example.donkey.domain.entity.Rule;
import com.example.donkey.dto.agent.RuleDraftAssistRequest;
import com.example.donkey.dto.agent.RuleDraftAssistResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 规则配置助手 Agent
 * 负责：自然语言 → 规则草案、参数建议、冲突校验
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RuleAssistAgentService {

    /**
     * 根据自然语言需求生成规则草案
     */
    public RuleDraftAssistResponse assistRuleDraft(RuleDraftAssistRequest request) {
        log.info("规则配置助手收到请求: deviceId={}, requirement={}",
                request.getDeviceId(), request.getNaturalLanguageRequirement());

        RuleDraftAssistResponse response = new RuleDraftAssistResponse();

        // 1. 解析自然语言需求
        Rule suggestedRule = parseNaturalLanguage(request);
        response.setSuggestedRule(suggestedRule);

        // 2. 生成参数建议
        List<RuleDraftAssistResponse.ParameterSuggestion> suggestions =
                generateParameterSuggestions(request, suggestedRule);
        response.setParameterSuggestions(suggestions);

        // 3. 冲突检测
        if (Boolean.TRUE.equals(request.getNeedConflictCheck())) {
            List<RuleDraftAssistResponse.ConflictWarning> warnings =
                    detectConflicts(request.getCurrentRule(), suggestedRule);
            response.setConflictWarnings(warnings);
        }

        // 4. 生成解释说明
        String explanation = generateExplanation(request, suggestedRule);
        response.setExplanation(explanation);

        // 5. 综合评估是否建议应用
        boolean recommendApply = response.getConflictWarnings() == null ||
                response.getConflictWarnings().isEmpty();
        response.setRecommendApply(recommendApply);

        return response;
    }

    /**
     * 解析自然语言生成规则草案
     */
    private Rule parseNaturalLanguage(RuleDraftAssistRequest request) {
        String requirement = request.getNaturalLanguageRequirement();
        String nlr = requirement == null ? "" : requirement.toLowerCase();

        Rule rule = request.getCurrentRule() != null ?
                cloneRule(request.getCurrentRule()) : new Rule();

        rule.setDeviceId(request.getDeviceId());

        // 简单关键词匹配
        if (nlr.contains("上方") || nlr.contains("上半区") || nlr.contains("上半区域")) {
            rule.setUpperRatio(0.5);
        }
        if (nlr.contains("10秒") || nlr.contains("10s")) {
            rule.setMinCount10s(extractNumber(nlr, 3));
        }
        if (nlr.contains("60秒") || nlr.contains("1分钟") || nlr.contains("60s")) {
            rule.setMinCount60s(extractNumber(nlr, 8));
        }
        if (nlr.contains("大面积") || nlr.contains("明显")) {
            rule.setMinArea(8000);
        } else if (nlr.contains("小面积")) {
            rule.setMinArea(3000);
        }

        // 默认值
        if (rule.getUpperRatio() == null) rule.setUpperRatio(0.5);
        if (rule.getMinArea() == null) rule.setMinArea(5000);
        if (rule.getMinAspectRatio() == null) rule.setMinAspectRatio(0.8);
        if (rule.getMaxAspectRatio() == null) rule.setMaxAspectRatio(3.0);
        if (rule.getMinCount10s() == null) rule.setMinCount10s(3);
        if (rule.getMinCount60s() == null) rule.setMinCount60s(8);
        if (rule.getMaxPositionVar() == null) rule.setMaxPositionVar(500.0);
        if (rule.getDedupTimeSec() == null) rule.setDedupTimeSec(20);
        if (rule.getDedupDistancePx() == null) rule.setDedupDistancePx(150.0);

        return rule;
    }

    /**
     * 生成参数建议
     */
    private List<RuleDraftAssistResponse.ParameterSuggestion> generateParameterSuggestions(
            RuleDraftAssistRequest request, Rule rule) {
        List<RuleDraftAssistResponse.ParameterSuggestion> suggestions = new ArrayList<>();

        if (rule.getMinCount10s() != null && rule.getMinCount10s() < 3) {
            RuleDraftAssistResponse.ParameterSuggestion s = new RuleDraftAssistResponse.ParameterSuggestion();
            s.setParameterName("minCount10s");
            s.setSuggestedValue(3);
            s.setReason("建议至少 3 帧以过滤偶然抖动");
            suggestions.add(s);
        }

        if (rule.getMinArea() != null && rule.getMinArea() < 4000) {
            RuleDraftAssistResponse.ParameterSuggestion s = new RuleDraftAssistResponse.ParameterSuggestion();
            s.setParameterName("minArea");
            s.setSuggestedValue(5000);
            s.setReason("面积过小可能导致误报，建议 ≥ 5000");
            suggestions.add(s);
        }

        return suggestions;
    }

    /**
     * 冲突检测
     */
    private List<RuleDraftAssistResponse.ConflictWarning> detectConflicts(
            Rule currentRule, Rule suggestedRule) {
        List<RuleDraftAssistResponse.ConflictWarning> warnings = new ArrayList<>();

        if (suggestedRule.getMinCount10s() != null && suggestedRule.getMinCount60s() != null
                && suggestedRule.getMinCount10s() > suggestedRule.getMinCount60s()) {
            RuleDraftAssistResponse.ConflictWarning w = new RuleDraftAssistResponse.ConflictWarning();
            w.setWarningType("逻辑矛盾");
            w.setDescription("10秒内帧数要求大于60秒内帧数，逻辑不合理");
            w.setSuggestion("建议 minCount10s <= minCount60s");
            warnings.add(w);
        }

        if (suggestedRule.getMinCount10s() != null && suggestedRule.getMinCount60s() != null
                && suggestedRule.getMinCount10s() >= 8 && suggestedRule.getMinCount60s() >= 30) {
            RuleDraftAssistResponse.ConflictWarning w = new RuleDraftAssistResponse.ConflictWarning();
            w.setWarningType("过于严格");
            w.setDescription("帧数要求过高，可能导致漏检");
            w.setSuggestion("建议适当降低阈值");
            warnings.add(w);
        }

        if (suggestedRule.getMinArea() != null && suggestedRule.getMinCount10s() != null
                && suggestedRule.getMinArea() < 3000 && suggestedRule.getMinCount10s() < 2) {
            RuleDraftAssistResponse.ConflictWarning w = new RuleDraftAssistResponse.ConflictWarning();
            w.setWarningType("过于宽松");
            w.setDescription("面积和帧数阈值都很低，可能导致大量误报");
            w.setSuggestion("建议提高至少一项阈值");
            warnings.add(w);
        }

        return warnings;
    }

    /**
     * 生成解释说明
     */
    private String generateExplanation(RuleDraftAssistRequest request, Rule rule) {
        StringBuilder sb = new StringBuilder();
        sb.append("根据您的需求“")
                .append(request.getNaturalLanguageRequirement())
                .append("”，我为您生成了以下规则配置：\n\n");

        sb.append("• 检测区域：").append(rule.getUpperRatio() != null && rule.getUpperRatio() >= 0.5 ? "上半区域" : "全区域").append("\n");
        sb.append("• 最小面积：").append(rule.getMinArea()).append(" 像素²\n");
        sb.append("• 10秒内最小帧数：").append(rule.getMinCount10s()).append(" 帧\n");
        sb.append("• 60秒内最小帧数：").append(rule.getMinCount60s()).append(" 帧\n");
        sb.append("\n这些参数可以在过滤误报的同时，尽量保证检测灵敏度。");

        return sb.toString();
    }

    private Rule cloneRule(Rule source) {
        Rule rule = new Rule();
        rule.setDeviceId(source.getDeviceId());
        rule.setUpperRatio(source.getUpperRatio());
        rule.setMinArea(source.getMinArea());
        rule.setMinAspectRatio(source.getMinAspectRatio());
        rule.setMaxAspectRatio(source.getMaxAspectRatio());
        rule.setMinCount10s(source.getMinCount10s());
        rule.setMinCount60s(source.getMinCount60s());
        rule.setMaxPositionVar(source.getMaxPositionVar());
        rule.setDedupTimeSec(source.getDedupTimeSec());
        rule.setDedupDistancePx(source.getDedupDistancePx());
        return rule;
    }

    private Integer extractNumber(String text, int defaultValue) {
        try {
            String[] parts = text.split("\\D+");
            for (String part : parts) {
                if (!part.isEmpty()) {
                    return Integer.parseInt(part);
                }
            }
        } catch (Exception e) {
            log.warn("提取数字失败", e);
        }
        return defaultValue;
    }
}