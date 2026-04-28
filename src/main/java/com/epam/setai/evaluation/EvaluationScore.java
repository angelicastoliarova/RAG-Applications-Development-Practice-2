package com.epam.setai.evaluation;

public record EvaluationScore(double score, String reasoning) {
    public EvaluationScore {
        if (Double.isNaN(score)) score = 0.0;
        if (score < 0.0) score = 0.0;
        if (score > 1.0) score = 1.0;
        if (reasoning == null || reasoning.isBlank()) reasoning = "No reasoning provided.";
    }
}
