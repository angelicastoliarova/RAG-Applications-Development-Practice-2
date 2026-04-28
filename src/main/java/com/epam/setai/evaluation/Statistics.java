package com.epam.setai.evaluation;

import java.util.List;

public final class Statistics {
    private Statistics() {}

    public static double median(List<Double> values) {
        if (values == null || values.isEmpty()) return 0.0;
        List<Double> sorted = values.stream()
                .filter(v -> v != null && !Double.isNaN(v))
                .sorted()
                .toList();
        if (sorted.isEmpty()) return 0.0;
        int size = sorted.size();
        int mid = size / 2;
        if (size % 2 == 1) return sorted.get(mid);
        return (sorted.get(mid - 1) + sorted.get(mid)) / 2.0;
    }
}
