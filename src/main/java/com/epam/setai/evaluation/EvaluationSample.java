package com.epam.setai.evaluation;

import java.util.List;

public record EvaluationSample(String userInput, String reference, List<String> retrievedContexts, String response) {
    public String getContextAsString() {
        if (retrievedContexts == null || retrievedContexts.isEmpty()) return "";
        return String.join("\n---\n", retrievedContexts);
    }
}
