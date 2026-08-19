package com.tokendiet.compression;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RedundancyDetectorTest {

    private final RedundancyDetector detector = new RedundancyDetector();

    @Test
    void nearDuplicateIsRedundant() {
        assertThat(detector.isRedundant(
                "The refund policy allows full refunds within 30 days.",
                List.of("Full refunds are allowed within 30 days under our refund policy."),
                0.75)).isTrue();
    }

    @Test
    void distinctSentenceIsNotRedundant() {
        assertThat(detector.isRedundant(
                "Shipping is free for orders over fifty dollars.",
                List.of("The refund policy allows full refunds within 30 days."),
                0.75)).isFalse();
    }

    @Test
    void emptyKeptListIsNeverRedundant() {
        assertThat(detector.isRedundant("Any sentence at all.", List.of(), 0.75)).isFalse();
    }
}
