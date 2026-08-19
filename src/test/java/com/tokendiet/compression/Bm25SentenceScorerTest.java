package com.tokendiet.compression;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class Bm25SentenceScorerTest {

    private final Bm25SentenceScorer scorer = new Bm25SentenceScorer();

    @Test
    void relevantSentenceScoresHigherThanUnrelated() {
        List<String> corpus = List.of(
                "Our refund policy allows full refunds within thirty days.",
                "Shipping is free for orders over fifty dollars."
        );
        double relevant = scorer.score("refund policy", corpus.get(0), corpus);
        double unrelated = scorer.score("refund policy", corpus.get(1), corpus);

        assertThat(relevant).isGreaterThan(unrelated);
        assertThat(unrelated).isZero();
    }

    @Test
    void noSharedContentTermsScoresZero() {
        double score = scorer.score(
                "refund policy",
                "The weather is nice today.",
                List.of("The weather is nice today."));
        assertThat(score).isZero();
    }

    @Test
    void stopwordOnlyQueryScoresZero() {
        double score = scorer.score(
                "what is the",
                "A sentence about nothing.",
                List.of("A sentence about nothing."));
        assertThat(score).isZero();
    }

    @Test
    void blankQueryOrSentenceScoresZero() {
        assertThat(scorer.score("", "hello there", List.of("hello there"))).isZero();
        assertThat(scorer.score("hello", "", List.of("hello"))).isZero();
    }
}
