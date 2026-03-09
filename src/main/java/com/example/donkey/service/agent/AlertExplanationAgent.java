package com.example.donkey.service.agent;

import com.example.donkey.dto.IngestEventRequest;
import com.example.donkey.dto.agent.AlertExplainRequest;
import com.example.donkey.dto.agent.AlertExplainResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AlertExplanationAgent {

    public AlertExplainResponse explain(AlertExplainRequest request) {
        AlertExplainResponse response = new AlertExplainResponse();
        response.setReasonCode(request.getReasonCode());

        String explanation = explainByReason(request.getReasonCode());
        response.setExplanation(explanation);

        List<String> handling = new ArrayList<>();
        List<String> optimization = new ArrayList<>();

        appendContextSuggestion(request.getEvent(), handling);
        appendReasonAdvice(request.getReasonCode(), handling, optimization);

        response.setHandlingSuggestions(handling);
        response.setRuleOptimizationHints(optimization);
        response.setOptimizationRecommended(!optimization.isEmpty());
        return response;
    }

    private String explainByReason(String reasonCode) {
        return switch (reasonCode) {
            case "effective_saved" -> "Event passed all rule checks and was saved as an effective event.";
            case "duplicate_raw" -> "Raw event was dropped because deviceId + frameIndex already exists.";
            case "filtered_basic_fail" -> "Event failed basic filter (upper-area, bbox area, or aspect ratio).";
            case "filtered_window_10s_fail" -> "Event failed 10-second count window threshold.";
            case "filtered_window_10s_var_fail" -> "Event failed 10-second motion consistency check.";
            case "dedup_skipped" -> "Event was considered duplicate in temporal-spatial dedup stage.";
            default -> "Unknown reason code; please inspect ingest pipeline logs.";
        };
    }

    private void appendReasonAdvice(String reasonCode, List<String> handling, List<String> optimization) {
        switch (reasonCode) {
            case "filtered_basic_fail" -> {
                handling.add("Check bbox quality, image resolution, and camera angle first.");
                optimization.add("If false negatives are high, decrease minArea or widen aspect ratio range.");
                optimization.add("If detections are mostly in lower frame, increase upperRatio.");
            }
            case "filtered_window_10s_fail" -> {
                handling.add("Inspect event continuity and frame sampling rate over the latest 10 seconds.");
                optimization.add("Reduce minCount10s when short-duration positives are being filtered.");
                optimization.add("Align minCount60s with minCount10s to avoid cross-window inconsistency.");
            }
            case "filtered_window_10s_var_fail" -> {
                handling.add("Check whether center points are jittering or almost static due to overlap false positives.");
                optimization.add("Increase allowed motion range by adjusting dedupDistancePx if true positives move more.");
                optimization.add("If detections are noisy, tighten maxPositionVar and improve detection confidence threshold.");
            }
            case "dedup_skipped" -> {
                handling.add("Review neighboring effective events to verify whether this was truly duplicated.");
                optimization.add("If distinct episodes are merged, reduce dedupTimeSec and/or dedupDistancePx.");
            }
            case "duplicate_raw" -> handling.add("Check source-side retry and idempotency policy for repeated frameIndex.");
            case "effective_saved" -> {
                handling.add("No immediate action needed; event is valid.");
                optimization.add("Aggregate repeated alerts and use explanation output for periodic rule tuning.");
            }
            default -> handling.add("No predefined advice for this reason code.");
        }
    }

    private void appendContextSuggestion(IngestEventRequest event, List<String> handling) {
        if (event == null) {
            return;
        }
        if (event.getYoloConf() < 0.4) {
            handling.add("Low yoloConf detected; verify model confidence threshold and scene quality.");
        }
        if (event.getContrastiveProb() < 0.4) {
            handling.add("Low contrastiveProb detected; verify classifier quality or retrain with hard samples.");
        }
        if (event.getImgSize() != null && event.getImgSize().getH() < 480) {
            handling.add("Low image height may reduce bbox stability; consider higher-resolution stream.");
        }
    }
}
