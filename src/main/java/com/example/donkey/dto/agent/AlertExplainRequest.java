package com.example.donkey.dto.agent;

import com.example.donkey.domain.entity.Rule;
import com.example.donkey.dto.IngestEventRequest;
import lombok.Data;

@Data
public class AlertExplainRequest {
    private String deviceId;
    private String reasonCode;
    private IngestEventRequest event;
    private Rule activeRule;
}
