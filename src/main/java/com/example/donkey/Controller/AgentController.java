package com.example.donkey.Controller;
import com.example.donkey.dto.agent.AlertExplainRequest;
import com.example.donkey.dto.agent.AlertExplainResponse;
import com.example.donkey.dto.agent.RuleDraftAssistRequest;
import com.example.donkey.dto.agent.RuleDraftAssistResponse;
import com.example.donkey.service.agent.AgentOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * AI Agent API 控制器
 */
@RestController
@RequestMapping("/api/v1/agent")
@RequiredArgsConstructor
@CrossOrigin
public class AgentController {

    private final AgentOrchestratorService orchestrator;

    /**
     * 规则配置辅助
     */
    @PostMapping("/rule-assist")
    public RuleDraftAssistResponse assistRuleDraft(
            @RequestBody RuleDraftAssistRequest request) {
        return orchestrator.assistRuleDraft(request);
    }

    /**
     * 告警解释
     */
    @PostMapping("/alert-explain")
    public AlertExplainResponse explainAlert(
            @RequestBody AlertExplainRequest request) {
        return orchestrator.explainAlert(request);
    }

    /**
     * 自动优化规则
     */
    @PostMapping("/auto-optimize")
    public RuleDraftAssistResponse autoOptimize(
            @RequestBody AlertExplainRequest request) {
        return orchestrator.autoOptimizeRule(request);
    }
}
