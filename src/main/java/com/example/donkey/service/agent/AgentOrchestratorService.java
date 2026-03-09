package com.example.donkey.service.agent;

import com.example.donkey.dto.agent.AlertExplainRequest;
import com.example.donkey.dto.agent.AlertExplainResponse;
import com.example.donkey.dto.agent.RuleDraftAssistRequest;
import com.example.donkey.dto.agent.RuleDraftAssistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AgentOrchestratorService {

    private final RuleConfigAssistantAgent ruleConfigAssistantAgent;
    private final AlertExplanationAgent alertExplanationAgent;

    public RuleDraftAssistResponse assistRuleDraft(RuleDraftAssistRequest request) {
        return ruleConfigAssistantAgent.draftRule(request);
    }

    public AlertExplainResponse explainAlert(AlertExplainRequest request) {
        return alertExplanationAgent.explain(request);
    }
}
