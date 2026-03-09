package com.example.donkey.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.donkey.domain.entity.Rule;
import com.example.donkey.dto.agent.RuleDraftAssistRequest;
import com.example.donkey.dto.agent.RuleDraftAssistResponse;
import com.example.donkey.mapper.RuleMapper;
import com.example.donkey.service.agent.AgentOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rules")
@RequiredArgsConstructor
public class RuleController {

    private final RuleMapper ruleMapper;
    private final AgentOrchestratorService agentOrchestratorService;

    @PostMapping("/assist/draft")
    public RuleDraftAssistResponse draftByNaturalLanguage(@RequestBody RuleDraftAssistRequest request) {
        if (request.getCurrentRule() == null && request.getDeviceId() != null) {
            Rule existing = ruleMapper.selectOne(
                    new LambdaQueryWrapper<Rule>().eq(Rule::getDeviceId, request.getDeviceId())
            );
            request.setCurrentRule(existing);
        }
        return agentOrchestratorService.assistRuleDraft(request);
    }

    @GetMapping("/{deviceId}")
    public Rule getByDeviceId(@PathVariable String deviceId) {
        return ruleMapper.selectOne(
                new LambdaQueryWrapper<Rule>().eq(Rule::getDeviceId, deviceId)
        );
    }

    @PostMapping
    public Rule create(@RequestBody Rule rule) {
        rule.setId(null);
        ruleMapper.insert(rule);
        return rule;
    }

    @PutMapping("/{deviceId}")
    public Rule update(@PathVariable String deviceId, @RequestBody Rule input) {
        Rule existing = ruleMapper.selectOne(
                new LambdaQueryWrapper<Rule>().eq(Rule::getDeviceId, deviceId)
        );
        if (existing == null) {
            return null;
        }

        existing.setUpperRatio(input.getUpperRatio());
        existing.setMinArea(input.getMinArea());
        existing.setMinAspectRatio(input.getMinAspectRatio());
        existing.setMaxAspectRatio(input.getMaxAspectRatio());
        existing.setMinCount10s(input.getMinCount10s());
        existing.setMinCount60s(input.getMinCount60s());
        existing.setMaxPositionVar(input.getMaxPositionVar());
        existing.setDedupTimeSec(input.getDedupTimeSec());
        existing.setDedupDistancePx(input.getDedupDistancePx());

        ruleMapper.updateById(existing);
        return existing;
    }
}
