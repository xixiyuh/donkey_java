package com.example.donkey.dto.agent;

import lombok.Data;

@Data
public class RuleDraft {
    private Double upperRatio;
    private Integer minArea;
    private Double minAspectRatio;
    private Double maxAspectRatio;
    private Integer minCount10s;
    private Integer minCount60s;
    private Double maxPositionVar;
    private Integer dedupTimeSec;
    private Double dedupDistancePx;
}
