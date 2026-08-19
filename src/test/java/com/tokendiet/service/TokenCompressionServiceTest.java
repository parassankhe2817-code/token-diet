package com.tokendiet.service;

import com.tokendiet.compression.Bm25SentenceScorer;
import com.tokendiet.compression.CompressionLevel;
import com.tokendiet.compression.RedundancyDetector;
import com.tokendiet.compression.SentenceSplitter;
import com.tokendiet.config.AppProperties;
import com.tokendiet.model.CompressionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenCompressionServiceTest {

    private TokenCompressionService service;
    private TokenCounterService tokenCounter;

    @BeforeEach
    void setUp() {
        AppProperties appProperties = new AppProperties();
        tokenCounter = new TokenCounterService(appProperties);
        service = new TokenCompressionService(
                new SentenceSplitter(),
                new Bm25SentenceScorer(),
                new RedundancyDetector(),
                tokenCounter,
                appProperties);
    }

    @Test
    void keepsRelevantSentencesAndRemovesIrrelevantOnes() {
        String context = "The refund policy allows full refunds within 30 days of purchase. "
                + "Shipping is free for orders over fifty dollars. "
                + "The weather forecast predicts rain tomorrow.";

        CompressionResult result = service.compress("refund policy", List.of(context));

        assertThat(result.keptSentences())
                .containsExactly("The refund policy allows full refunds within 30 days of purchase.");
        assertThat(result.removedSentences())
                .containsExactly(
                        "Shipping is free for orders over fifty dollars.",
                        "The weather forecast predicts rain tomorrow.");
    }

    @Test
    void redundantSentencesAreDropped() {
        String context = "The refund policy allows full refunds within 30 days. "
                + "Full refunds are allowed within 30 days under our refund policy.";

        CompressionResult result = service.compress("refund policy", List.of(context));

        assertThat(result.keptSentences())
                .containsExactly("The refund policy allows full refunds within 30 days.");
        assertThat(result.removedSentences())
                .containsExactly("Full refunds are allowed within 30 days under our refund policy.");
    }

    @Test
    void keepsOriginalOrderOfSelectedSentences() {
        String context = "Alpha beta gamma. Xyzzy unrelated. Delta epsilon zeta.";

        CompressionResult result = service.compress("beta epsilon", List.of(context));

        assertThat(result.keptSentences())
                .containsExactly("Alpha beta gamma.", "Delta epsilon zeta.");
        assertThat(result.removedSentences()).containsExactly("Xyzzy unrelated.");
    }

    @Test
    void reportsTokenCountsAndCompressionPercentage() {
        String context = ("The refund policy allows full refunds within 30 days. "
                + "Shipping details are irrelevant here. ").repeat(30);

        CompressionResult result = service.compress("refund policy", List.of(context));

        assertThat(result.originalTokenCount()).isGreaterThan(0);
        assertThat(result.compressedTokenCount()).isLessThan(result.originalTokenCount());
        assertThat(result.tokensSaved())
                .isEqualTo(result.originalTokenCount() - result.compressedTokenCount());
        assertThat(result.compressionPercentage()).isGreaterThan(0);
        assertThat(result.compressionPercentage()).isLessThanOrEqualTo(100);
    }

    @Test
    void tokenMetricsUseTheRealTokenizer() {
        String context = "The refund policy allows full refunds within 30 days. "
                + "Shipping details are irrelevant here.";

        CompressionResult result = service.compress("refund policy", List.of(context));

        // Counts must come from the BPE tokenizer, and the metrics must be
        // exactly the required formulas.
        assertThat(result.originalTokenCount())
                .isEqualTo(tokenCounter.countTokens(result.originalContext()));
        assertThat(result.compressedTokenCount())
                .isEqualTo(tokenCounter.countTokens(result.compressedContext()));
        assertThat(result.tokensSaved())
                .isEqualTo(result.originalTokenCount() - result.compressedTokenCount());
        double expectedPercentage = Math.round(
                100.0 * result.tokensSaved() / result.originalTokenCount() * 10.0) / 10.0;
        assertThat(result.compressionPercentage()).isEqualTo(expectedPercentage);
    }

    @Test
    void nothingRemovedYieldsZeroCompression() {
        // Only relevant sentences present -> everything is kept -> 0% compression.
        CompressionResult result = service.compress(
                "refund", List.of("The refund policy is simple."));

        assertThat(result.keptSentences()).hasSize(1);
        assertThat(result.removedSentences()).isEmpty();
        assertThat(result.compressedTokenCount()).isEqualTo(result.originalTokenCount());
        assertThat(result.tokensSaved()).isZero();
        assertThat(result.compressionPercentage()).isZero();
    }

    @Test
    void blankInputProducesEmptyResult() {
        CompressionResult result = service.compress("refund policy", List.of());

        assertThat(result.originalContext()).isEmpty();
        assertThat(result.keptSentences()).isEmpty();
        assertThat(result.removedSentences()).isEmpty();
        assertThat(result.originalTokenCount()).isZero();
        assertThat(result.compressedTokenCount()).isZero();
        assertThat(result.tokensSaved()).isZero();
        assertThat(result.compressionPercentage()).isZero();
    }

    @Test
    void balancedLevelMatchesDefaultBehaviour() {
        String context = "The refund policy allows full refunds within 30 days. "
                + "Shipping is free for orders over fifty dollars. "
                + "The weather forecast predicts rain tomorrow.";

        CompressionResult viaDefault = service.compress("refund policy", List.of(context));
        CompressionResult viaBalanced = service.compress(
                "refund policy", List.of(context), CompressionLevel.BALANCED);

        assertThat(viaBalanced.keptSentences()).isEqualTo(viaDefault.keptSentences());
        assertThat(viaBalanced.removedSentences()).isEqualTo(viaDefault.removedSentences());
        assertThat(viaBalanced.compressedTokenCount()).isEqualTo(viaDefault.compressedTokenCount());
        assertThat(viaBalanced.compressionPercentage()).isEqualTo(viaDefault.compressionPercentage());
    }

    @Test
    void compressionLevelsTuneAggressivenessWithoutHittingAnArbitraryTarget() {
        // S1 + S2 carry the answer; S2 is near-duplicate of S1. S3 is relevant.
        // S4/S5 are completely unrelated (score 0, dropped at every level).
        String context = "Customers can request a full refund within 30 days of delivery. "
                + "Customers can request a full refund within 30 days of delivery, and this request "
                + "for a full refund is fully available to every customer. "
                + "Refund processing takes seven business days after the item is inspected. "
                + "Our company was founded in 2015 and is headquartered in Lisbon. "
                + "Free shipping is available on all orders above fifty dollars.";

        CompressionResult low = service.compress("refund policy", List.of(context), CompressionLevel.LOW);
        CompressionResult balanced = service.compress(
                "refund policy", List.of(context), CompressionLevel.BALANCED);
        CompressionResult aggressive = service.compress(
                "refund policy", List.of(context), CompressionLevel.AGGRESSIVE);

        // Low keeps at least as much as balanced, balanced at least as much as aggressive.
        assertThat(low.keptSentences().size())
                .isGreaterThanOrEqualTo(balanced.keptSentences().size());
        assertThat(balanced.keptSentences().size())
                .isGreaterThanOrEqualTo(aggressive.keptSentences().size());
        // Compression percentage follows the same direction.
        assertThat(aggressive.compressionPercentage())
                .isGreaterThanOrEqualTo(balanced.compressionPercentage());
        assertThat(balanced.compressionPercentage())
                .isGreaterThanOrEqualTo(low.compressionPercentage());

        // Aggressive drops the near-duplicate sentence as redundant...
        assertThat(aggressive.keptSentences())
                .contains("Customers can request a full refund within 30 days of delivery.");
        assertThat(aggressive.removedSentences())
                .contains("Customers can request a full refund within 30 days of delivery, and this request "
                        + "for a full refund is fully available to every customer.");
        // ...while the unrelated sentences are dropped at every level.
        assertThat(low.removedSentences())
                .contains("Our company was founded in 2015 and is headquartered in Lisbon.");
        assertThat(aggressive.removedSentences())
                .contains("Our company was founded in 2015 and is headquartered in Lisbon.");
    }

    @Test
    void levelCapTrimsExcessRelevantSentencesPreferringHighestScores() {
        // Six relevant sentences (all share the query term) plus noise.
        // Aggressive's cap trims the least relevant of the relevant ones;
        // low keeps everything relevant. The most relevant sentence always survives.
        String context = "The refund policy allows full refunds within 30 days. "
                + "A refund is processed within seven business days. "
                + "Customers can request a refund through the online portal. "
                + "Refund requests require the original receipt and packaging. "
                + "Restocking fees apply to all refund orders for electronics. "
                + "Defective items get a full refund and free return shipping. "
                + "Shipping is free for orders over fifty dollars. "
                + "The weather forecast predicts rain tomorrow. "
                + "Our company was founded in 2015 and is headquartered in Lisbon. "
                + "The engineering team enjoys monthly hackathons at the office retreat. "
                + "Free coffee is available in the break room for all employees.";

        CompressionResult low = service.compress("refund policy", List.of(context), CompressionLevel.LOW);
        CompressionResult aggressive = service.compress(
                "refund policy", List.of(context), CompressionLevel.AGGRESSIVE);

        // Aggressive keeps at most its cap and strictly less than low.
        assertThat(aggressive.keptSentences().size())
                .isLessThanOrEqualTo(CompressionLevel.AGGRESSIVE.getMaxSentences());
        assertThat(aggressive.keptSentences().size()).isLessThan(low.keptSentences().size());
        // The trimming is an explicit cap of relevant survivors, not relevance filtering.
        assertThat(aggressive.sentenceEvaluations())
                .filteredOn(e -> "capped".equals(e.reason()))
                .isNotEmpty();
        // The single most relevant sentence is always retained.
        assertThat(aggressive.keptSentences())
                .contains("The refund policy allows full refunds within 30 days.");
        // Unrelated noise is dropped at every level regardless of the cap.
        assertThat(low.removedSentences())
                .contains("The weather forecast predicts rain tomorrow.",
                        "The engineering team enjoys monthly hackathons at the office retreat.");
    }

    @Test
    void mostRelevantSentenceIsAlwaysKeptAtEveryLevel() {
        String context = "Customers can request a full refund within 30 days of delivery. "
                + "Refund processing takes seven business days after the item is inspected. "
                + "Our company was founded in 2015 and is headquartered in Lisbon. "
                + "Free shipping is available on all orders above fifty dollars.";

        CompressionResult balanced = service.compress("refund policy", List.of(context), CompressionLevel.BALANCED);
        String topSentence = balanced.sentenceEvaluations().stream()
                .max(java.util.Comparator.comparingDouble(e -> e.bm25Score()))
                .orElseThrow()
                .text();

        for (CompressionLevel level : CompressionLevel.values()) {
            CompressionResult result = service.compress("refund policy", List.of(context), level);
            assertThat(result.keptSentences())
                    .as("level %s must keep the most relevant sentence", level)
                    .contains(topSentence);
        }
    }

    @Test
    void compressionLevelParsing() {
        assertThat(CompressionLevel.from(null)).isEqualTo(CompressionLevel.BALANCED);
        assertThat(CompressionLevel.from(" ")).isEqualTo(CompressionLevel.BALANCED);
        assertThat(CompressionLevel.from("low")).isEqualTo(CompressionLevel.LOW);
        assertThat(CompressionLevel.from("LOW")).isEqualTo(CompressionLevel.LOW);
        assertThat(CompressionLevel.from("Aggressive")).isEqualTo(CompressionLevel.AGGRESSIVE);
        assertThat(CompressionLevel.from("balanced")).isEqualTo(CompressionLevel.BALANCED);
        assertThatThrownBy(() -> CompressionLevel.from("extreme"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
