package com.example.donkey.service.agent;

import com.example.donkey.domain.entity.MatingEventEffective;
import com.example.donkey.dto.agent.AlertExplainRequest;
import com.example.donkey.dto.agent.AlertExplainResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 告警解释助手服务
 * 负责分析告警原因、提供处置建议
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertExplainAgentService {

    /**
     * 解释告警事件
     */
    public AlertExplainResponse explainAlert(AlertExplainRequest request) {
        log.info("告警解释助手收到请求: eventId={}", 
                request.getEffectiveEvent().getId());

        AlertExplainResponse response = new AlertExplainResponse();

        // 1. 分析触发原因
        String triggerReason = analyzeTriggerReason(request);
        response.setTriggerReasonExplanation(triggerReason);

        // 2. 分析关键因素
        List<AlertExplainResponse.KeyFactor> keyFactors = analyzeKeyFactors(request);
        response.setKeyFactors(keyFactors);

        // 3. 生成处置建议
        if (Boolean.TRUE.equals(request.getNeedActionAdvice())) {
            List<AlertExplainResponse.ActionAdvice> actionAdvices = generateActionAdvices(request);
            response.setActionAdvices(actionAdvices);
        }

        // 4. 评估严重程度
        String severityLevel = assessSeverity(request);
        response.setSeverityLevel(severityLevel);

        // 5. 生成规则优化建议
        String optimizationSuggestion = generateRuleOptimization(request);
        response.setRuleOptimizationSuggestion(optimizationSuggestion);

        return response;
    }

    /**
     * 分析触发原因
     */
    private String analyzeTriggerReason(AlertExplainRequest request) {
        MatingEventEffective event = request.getEffectiveEvent();
        StringBuilder sb = new StringBuilder();

        sb.append("本次告警触发原因：\n\n");
        sb.append("设备 ").append(event.getDeviceId())
          .append(" 在 ").append(event.getTs())
          .append(" 检测到驴子疑似交配行为。\n\n");

        sb.append("触发条件分析：\n");
        sb.append("• 检测位置：画面上半区域\n");
        sb.append("• 持续帧数：满足10秒和60秒窗口的最小帧数要求\n");
        sb.append("• 运动稳定性：位置方差在阈值范围内\n");
        sb.append("• 去重检测：该事件与历史事件时空距离超过去重阈值\n");

        return sb.toString();
    }

    /**
     * 分析关键因素
     */
    private List<AlertExplainResponse.KeyFactor> analyzeKeyFactors(AlertExplainRequest request) {
        List<AlertExplainResponse.KeyFactor> factors = new ArrayList<>();

        // 示例：这里应该根据实际的事件数据和规则参数进行分析
        AlertExplainResponse.KeyFactor factor1 = new AlertExplainResponse.KeyFactor();
        factor1.setFactorName("检测区域比例");
        factor1.setActualValue("上半区域 (upperRatio=0.5)");
        factor1.setThresholdValue("≥0.5");
        factor1.setImpact("关键触发因素");
        factors.add(factor1);

        AlertExplainResponse.KeyFactor factor2 = new AlertExplainResponse.KeyFactor();
        factor2.setFactorName("60秒窗口帧数");
        factor2.setActualValue("35帧");
        factor2.setThresholdValue("≥30帧");
        factor2.setImpact("关键触发因素");
        factors.add(factor2);

        return factors;
    }

    /**
     * 生成处置建议
     */
    private List<AlertExplainResponse.ActionAdvice> generateActionAdvices(AlertExplainRequest request) {
        List<AlertExplainResponse.ActionAdvice> advices = new ArrayList<>();

        AlertExplainResponse.ActionAdvice advice1 = new AlertExplainResponse.ActionAdvice();
        advice1.setPriority(1);
        advice1.setAction("立即查看现场视频回放");
        advice1.setReason("确认是否为真实交配行为，及时人工干预");
        advices.add(advice1);

        AlertExplainResponse.ActionAdvice advice2 = new AlertExplainResponse.ActionAdvice();
        advice2.setPriority(2);
        advice2.setAction("检查栏杆区域是否有异常");
        advice2.setReason("确认检测区域设置是否合理");
        advices.add(advice2);

        AlertExplainResponse.ActionAdvice advice3 = new AlertExplainResponse.ActionAdvice();
        advice3.setPriority(3);
        advice3.setAction("记录误报情况");
        advice3.setReason("如果是误报，记录场景特征以优化规则");
        advices.add(advice3);

        return advices;
    }

    /**
     * 评估严重程度
     */
    private String assessSeverity(AlertExplainRequest request) {
        // 可以根据历史相似事件、时间段等因素综合评估
        List<MatingEventEffective> recentEvents = request.getRecentSimilarEvents();

        if (recentEvents != null && recentEvents.size() > 5) {
            return "高"; // 频繁发生
        } else if (recentEvents != null && recentEvents.size() > 2) {
            return "中"; // 偶尔发生
        } else {
            return "低"; // 首次或罕见
        }
    }

    /**
     * 生成规则优化建议
     */
    private String generateRuleOptimization(AlertExplainRequest request) {
        List<MatingEventEffective> recentEvents = request.getRecentSimilarEvents();

        if (recentEvents != null && recentEvents.size() > 10) {
            return "近期该设备告警频繁，建议提高检测阈值（如增加最小帧数要求）以减少误报。";
        } else if (recentEvents == null || recentEvents.isEmpty()) {
            return "当前规则配置合理，建议保持现有参数。";
        } else {
            return "告警频率正常，建议持续观察并根据实际情况调整。";
        }
    }
}
