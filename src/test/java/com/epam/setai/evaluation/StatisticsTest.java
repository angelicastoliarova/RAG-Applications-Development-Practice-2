package com.epam.setai.evaluation;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StatisticsTest {
    @Test
    void shouldReturnZeroForNullOrEmptyInput() {
        assertThat(Statistics.median(null)).isZero();
        assertThat(Statistics.median(Collections.emptyList())).isZero();
    }

    @Test
    void shouldCalculateMedianForOddNumberOfValues() {
        assertThat(Statistics.median(List.of(0.1, 0.9, 0.5))).isEqualTo(0.5);
    }

    @Test
    void shouldCalculateMedianForEvenNumberOfValues() {
        assertThat(Statistics.median(List.of(0.1, 0.3, 0.7, 0.9))).isEqualTo(0.5);
    }

    @Test
    void shouldIgnoreInvalidValues() {
        assertThat(Statistics.median(Arrays.asList(Double.NaN, 0.4, null, 0.8))).isEqualTo(0.6);
    }
}
