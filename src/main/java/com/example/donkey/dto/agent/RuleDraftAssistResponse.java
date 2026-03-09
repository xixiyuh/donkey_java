package com.example.donkey.dto.agent;

import lombok.Data;

import java.util.List;

@Data
public class RuleDraftAssistResponse {
    private RuleDraft ruleDraft;
    private List<String> parameterSuggestions;
    private List<String> conflicts;
    private boolean valid;
    private String summary;
}
