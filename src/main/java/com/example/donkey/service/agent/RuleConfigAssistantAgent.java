package com.example.donkey.service.agent;

import com.example.donkey.domain.entity.Rule;
import com.example.donkey.dto.agent.RuleDraft;
import com.example.donkey.dto.agent.RuleDraftAssistRequest;
import com.example.donkey.dto.agent.RuleDraftAssistResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RuleConfigAssistantAgent {

    public RuleDraftAssistResponse draftRule(RuleDraftAssistRequest request) {
        Rule baseRule = request.getCurrentRule() != null ? request.getCurrentRule() : defaultRule(request.getDeviceId());
        RuleDraft draft = copyFromRule(baseRule);

        List<String> suggestions = new ArrayList<>();
        applyNaturalLanguageInstruction(request.getInstruction(), draft, baseRule, suggestions);

        List<String> conflicts = validate(draft);
        RuleDraftAssistResponse response = new RuleDraftAssistResponse();
        response.setRuleDraft(draft);
        response.setParameterSuggestions(suggestions);
        response.setConflicts(conflicts);
        response.setValid(conflicts.isEmpty());
        response.setSummary(buildSummary(suggestions, conflicts));
        return response;
    }

    private void applyNaturalLanguageInstruction(String text, RuleDraft draft, Rule base, List<String> suggestions) {
        if (text == null || text.isBlank()) {
            suggestions.add("No natural language instruction was provided, returned current/default rule as draft.");
            return;
        }

        Double upperRatio = parseDouble(text, "(上半区|上半区域|upper[_\\s-]?ratio)[^0-9]*(\\d+(?:\\.\\d+)?)");
        if (upperRatio != null) {
            double v = upperRatio > 1 ? upperRatio / 100.0 : upperRatio;
            draft.setUpperRatio(v);
            suggestions.add("upperRatio: " + base.getUpperRatio() + " -> " + v);
        }

        Integer minArea = parseInteger(text, "(最小面积|min[_\\s-]?area)[^0-9]*(\\d+)");
        if (minArea != null) {
            draft.setMinArea(minArea);
            suggestions.add("minArea: " + base.getMinArea() + " -> " + minArea);
        }

        Double minAspect = parseDouble(text, "(最小宽高比|min[_\\s-]?aspect[_\\s-]?ratio)[^0-9]*(\\d+(?:\\.\\d+)?)");
        if (minAspect != null) {
            draft.setMinAspectRatio(minAspect);
            suggestions.add("minAspectRatio: " + base.getMinAspectRatio() + " -> " + minAspect);
        }

        Double maxAspect = parseDouble(text, "(最大宽高比|max[_\\s-]?aspect[_\\s-]?ratio)[^0-9]*(\\d+(?:\\.\\d+)?)");
        if (maxAspect != null) {
            draft.setMaxAspectRatio(maxAspect);
            suggestions.add("maxAspectRatio: " + base.getMaxAspectRatio() + " -> " + maxAspect);
        }

        Integer minCount10s = parseInteger(text, "(10\\s*s|10秒)[^0-9]*(\\d+)");
        if (minCount10s != null && containsAny(text, "至少", "min", "count", "次数", "触发")) {
            draft.setMinCount10s(minCount10s);
            suggestions.add("minCount10s: " + base.getMinCount10s() + " -> " + minCount10s);
        }

        Integer minCount60s = parseInteger(text, "(60\\s*s|60秒)[^0-9]*(\\d+)");
        if (minCount60s != null && containsAny(text, "至少", "min", "count", "次数", "触发")) {
            draft.setMinCount60s(minCount60s);
            suggestions.add("minCount60s: " + base.getMinCount60s() + " -> " + minCount60s);
        }

        Double maxPositionVar = parseDouble(text, "(位置方差|max[_\\s-]?position[_\\s-]?var)[^0-9]*(\\d+(?:\\.\\d+)?)");
        if (maxPositionVar != null) {
            draft.setMaxPositionVar(maxPositionVar);
            suggestions.add("maxPositionVar: " + base.getMaxPositionVar() + " -> " + maxPositionVar);
        }

        Integer dedupTimeSec = parseInteger(text, "(去重时间|dedup[_\\s-]?time)[^0-9]*(\\d+)");
        if (dedupTimeSec != null) {
            draft.setDedupTimeSec(dedupTimeSec);
            suggestions.add("dedupTimeSec: " + base.getDedupTimeSec() + " -> " + dedupTimeSec);
        }

        Double dedupDistance = parseDouble(text, "(去重距离|dedup[_\\s-]?distance)[^0-9]*(\\d+(?:\\.\\d+)?)");
        if (dedupDistance != null) {
            draft.setDedupDistancePx(dedupDistance);
            suggestions.add("dedupDistancePx: " + base.getDedupDistancePx() + " -> " + dedupDistance);
        }

        if (suggestions.isEmpty()) {
            suggestions.add("No explicit parameter pattern parsed; keeping base rule values.");
        }
    }

    private List<String> validate(RuleDraft draft) {
        List<String> conflicts = new ArrayList<>();
        if (draft.getUpperRatio() == null || draft.getUpperRatio() <= 0 || draft.getUpperRatio() > 1) {
            conflicts.add("upperRatio must be in (0, 1].");
        }
        if (draft.getMinArea() == null || draft.getMinArea() <= 0) {
            conflicts.add("minArea must be > 0.");
        }
        if (draft.getMinAspectRatio() == null || draft.getMaxAspectRatio() == null
                || draft.getMinAspectRatio() <= 0 || draft.getMaxAspectRatio() <= 0
                || draft.getMinAspectRatio() > draft.getMaxAspectRatio()) {
            conflicts.add("aspect ratio range is invalid: minAspectRatio must be <= maxAspectRatio and > 0.");
        }
        if (draft.getMinCount10s() == null || draft.getMinCount10s() <= 0) {
            conflicts.add("minCount10s must be > 0.");
        }
        if (draft.getMinCount60s() == null || draft.getMinCount60s() <= 0) {
            conflicts.add("minCount60s must be > 0.");
        }
        if (draft.getMinCount10s() != null && draft.getMinCount60s() != null
                && draft.getMinCount60s() < draft.getMinCount10s()) {
            conflicts.add("minCount60s should be >= minCount10s.");
        }
        if (draft.getMaxPositionVar() == null || draft.getMaxPositionVar() <= 0) {
            conflicts.add("maxPositionVar must be > 0.");
        }
        if (draft.getDedupTimeSec() == null || draft.getDedupTimeSec() <= 0) {
            conflicts.add("dedupTimeSec must be > 0.");
        }
        if (draft.getDedupDistancePx() == null || draft.getDedupDistancePx() <= 0) {
            conflicts.add("dedupDistancePx must be > 0.");
        }
        return conflicts;
    }

    private String buildSummary(List<String> suggestions, List<String> conflicts) {
        if (!conflicts.isEmpty()) {
            return "Draft generated with " + conflicts.size() + " conflict(s). Review conflicts before applying.";
        }
        return "Draft generated successfully with " + suggestions.size() + " parsed suggestion(s).";
    }

    private Rule defaultRule(String deviceId) {
        Rule rule = new Rule();
        rule.setDeviceId(deviceId);
        rule.setUpperRatio(0.5);
        rule.setMinArea(5000);
        rule.setMinAspectRatio(0.8);
        rule.setMaxAspectRatio(3.0);
        rule.setMinCount10s(5);
        rule.setMinCount60s(30);
        rule.setMaxPositionVar(500.0);
        rule.setDedupTimeSec(20);
        rule.setDedupDistancePx(150.0);
        return rule;
    }

    private RuleDraft copyFromRule(Rule rule) {
        RuleDraft draft = new RuleDraft();
        draft.setUpperRatio(rule.getUpperRatio());
        draft.setMinArea(rule.getMinArea());
        draft.setMinAspectRatio(rule.getMinAspectRatio());
        draft.setMaxAspectRatio(rule.getMaxAspectRatio());
        draft.setMinCount10s(rule.getMinCount10s());
        draft.setMinCount60s(rule.getMinCount60s());
        draft.setMaxPositionVar(rule.getMaxPositionVar());
        draft.setDedupTimeSec(rule.getDedupTimeSec());
        draft.setDedupDistancePx(rule.getDedupDistancePx());
        return draft;
    }

    private boolean containsAny(String text, String... keywords) {
        String lower = text.toLowerCase();
        for (String keyword : keywords) {
            if (lower.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private Integer parseInteger(String text, String regex) {
        Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(2));
        }
        return null;
    }

    private Double parseDouble(String text, String regex) {
        Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(text);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(2));
        }
        return null;
    }
}
