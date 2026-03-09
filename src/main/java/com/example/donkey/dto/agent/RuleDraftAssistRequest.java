package com.example.donkey.dto.agent;

import com.example.donkey.domain.entity.Rule;
import lombok.Data;

@Data
public class RuleDraftAssistRequest {
    private String deviceId;
    private String instruction;
    private Rule currentRule;
}
