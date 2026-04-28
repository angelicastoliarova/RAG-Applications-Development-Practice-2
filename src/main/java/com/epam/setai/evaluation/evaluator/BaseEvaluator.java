package com.epam.setai.evaluation.evaluator;

import com.epam.setai.evaluation.EvaluationSample;
import com.epam.setai.evaluation.EvaluationScore;
import com.epam.setai.evaluation.LlmClient;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public abstract class BaseEvaluator {
    protected final String name;
    protected final LlmClient llmClient;

    protected BaseEvaluator(String name, LlmClient llmClient) {
        this.name = name;
        this.llmClient = llmClient;
    }

    public abstract EvaluationScore evaluate(EvaluationSample sample);

    public String getName() { return name; }

    protected EvaluationScore score(double score, String reasoning) {
        return new EvaluationScore(score, reasoning);
    }

    protected double overlapScore(String left, String right) {
        Set<String> a = words(left);
        Set<String> b = words(right);
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        long overlap = a.stream().filter(b::contains).count();
        return Math.min(1.0, overlap / (double) Math.min(a.size(), b.size()));
    }

    protected boolean containsAny(String text, String... terms) {
        String lower = text == null ? "" : text.toLowerCase();
        return Arrays.stream(terms).anyMatch(lower::contains);
    }

    private Set<String> words(String value) {
        if (value == null || value.isBlank()) return Set.of();
        Set<String> stop = Set.of("the", "and", "for", "with", "that", "this", "from", "into", "your", "what", "when", "where", "which", "should", "would", "could", "about", "using", "used", "application", "student", "mentor");
        Set<String> result = new HashSet<>();
        Arrays.stream(value.toLowerCase().split("\\W+"))
                .filter(word -> word.length() > 3)
                .filter(word -> !stop.contains(word))
                .forEach(result::add);
        return result;
    }
}
