package com.tokendiet.evaluation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnswerSimilarityTest {

    @Test
    void identicalTextScoresFullSimilarity() {
        assertThat(AnswerSimilarity.similarity(
                "Refunds are allowed within 30 days.", "Refunds are allowed within 30 days."))
                .isEqualTo(100.0);
    }

    @Test
    void identicalContentIgnoringStopwordsStillScoresHigh() {
        // Stopwords are ignored, so only content words matter.
        assertThat(AnswerSimilarity.similarity(
                "Customers can request a full refund", "customers request a full refund"))
                .isGreaterThan(50.0);
    }

    @Test
    void completelyDisjointTextScoresZero() {
        assertThat(AnswerSimilarity.similarity(
                "Refund policy is simple.", "The weather forecast predicts rain."))
                .isEqualTo(0.0);
    }

    @Test
    void partialOverlapScoresBetweenZeroAndFull() {
        double score = AnswerSimilarity.similarity(
                "Refund policy allows full refunds within 30 days.",
                "Refunds are processed within 30 days after inspection.");
        assertThat(score).isGreaterThan(0.0).isLessThan(100.0);
    }

    @Test
    void blankInputsAreHandled() {
        assertThat(AnswerSimilarity.similarity(null, "some answer")).isEqualTo(0.0);
        assertThat(AnswerSimilarity.similarity("", "some answer")).isEqualTo(0.0);
        assertThat(AnswerSimilarity.similarity("", "")).isEqualTo(100.0);
    }
}