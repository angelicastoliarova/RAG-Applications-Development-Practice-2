package com.epam.setai.app;

import com.epam.setai.evaluation.config.AppConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class MentorDb {
    private final List<String> documents = new CopyOnWriteArrayList<>();
    private int maxResults;
    private double minScore;

    public MentorDb init() {
        this.maxResults = AppConfig.getInt("RETRIEVER_MAX_RESULTS", 3);
        this.minScore = AppConfig.getDouble("RETRIEVER_SIMILARITY_THRESHOLD", 0.50);
        return this;
    }

    public List<String> insertDocuments() {
        return insertDocuments(AppConfig.get("DOCUMENTS_PATH", "src/test/resources/documents"));
    }

    public List<String> insertDocuments(String documentsPath) {
        documents.clear();
        try {
            Files.list(Path.of(documentsPath))
                    .filter(path -> path.toString().endsWith(".md"))
                    .sorted()
                    .map(this::read)
                    .forEach(documents::add);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load documents from " + documentsPath, e);
        }
        return List.copyOf(documents);
    }

    public List<String> retrieveContexts(String question) {
        String query = normalize(question);
        return documents.stream()
                .map(doc -> new ScoredContext(doc, score(query, normalize(doc))))
                .sorted(Comparator.comparingDouble(ScoredContext::score).reversed())
                .filter(scored -> scored.score() >= minScore || hasImportantOverlap(query, normalize(scored.context())))
                .limit(maxResults)
                .map(ScoredContext::context)
                .toList();
    }

    public List<String> getDocuments() {
        return List.copyOf(documents);
    }

    private String read(Path path) {
        try { return Files.readString(path); }
        catch (IOException e) { throw new RuntimeException("Failed to read " + path, e); }
    }

    private double score(String query, String document) {
        Set<String> q = words(query);
        Set<String> d = words(document);
        if (q.isEmpty() || d.isEmpty()) return 0.0;
        long overlap = q.stream().filter(d::contains).count();
        double value = overlap / (double) q.size();
        if (hasImportantOverlap(query, document)) value += 0.35;
        return Math.min(1.0, value);
    }

    private boolean hasImportantOverlap(String query, String document) {
        for (String term : List.of("rag", "retrieval", "generation", "embedding", "context", "faithfulness",
                "relevancy", "recall", "precision", "similarity", "accuracy", "adversarial", "mentor", "socratic", "prompt")) {
            if (query.contains(term) && document.contains(term)) return true;
        }
        return false;
    }

    private Set<String> words(String value) {
        if (value == null || value.isBlank()) return Set.of();
        Set<String> stop = Set.of("the", "and", "for", "with", "that", "this", "from", "into", "your", "what", "when", "where", "which", "should", "would", "could", "about", "using", "used");
        Set<String> result = new HashSet<>();
        Arrays.stream(value.toLowerCase().split("\\W+"))
                .filter(w -> w.length() > 3)
                .filter(w -> !stop.contains(w))
                .forEach(result::add);
        return result;
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private record ScoredContext(String context, double score) {}
}
