package com.tokendiet.compression;

/**
 * Configurable compression aggressiveness for the Token-Diet pipeline.
 *
 * <p>Levels tune the BM25 relevance cutoff, the Jaccard redundancy threshold
 * and a soft cap on retained sentences rather than chasing an arbitrary token
 * target. Relevance is never sacrificed to hit a percentage: every level keeps
 * the highest-scoring sentences first, and the cap only trims the least
 * relevant of the already-relevant survivors — so aggressive always retains
 * the content that answers the question, just less of it.
 *
 * <p>Each level is expressed relative to the configured base thresholds
 * ({@code app.compression.min-relevance} / {@code app.compression.redundancy-threshold}),
 * so {@code BALANCED} keeps exactly the configured behaviour.
 */
public enum CompressionLevel {

    /** Keep more context: very low relevance bar, only obvious duplicates dropped. */
    LOW(0.2, 0.10, 12),

    /** Default behaviour: configured base thresholds. */
    BALANCED(1.0, 0.0, 6),

    /** Maximum reduction: higher relevance bar, near-duplicates dropped sooner. */
    AGGRESSIVE(2.5, -0.20, 4);

    private final double relevanceFactor;
    private final double redundancyDelta;
    private final int maxSentences;

    CompressionLevel(double relevanceFactor, double redundancyDelta, int maxSentences) {
        this.relevanceFactor = relevanceFactor;
        this.redundancyDelta = redundancyDelta;
        this.maxSentences = maxSentences;
    }

    /**
     * Effective minimum relevance for the given configured base value.
     */
    public double effectiveMinRelevance(double baseMinRelevance) {
        return baseMinRelevance * relevanceFactor;
    }

    /**
     * Effective redundancy threshold for the given configured base value,
     * clamped to a sane range so redundancy detection never breaks.
     */
    public double effectiveRedundancyThreshold(double baseRedundancyThreshold) {
        return Math.max(0.30, Math.min(0.95, baseRedundancyThreshold + redundancyDelta));
    }

    /**
     * Maximum number of sentences this level retains. After relevance and
     * redundancy filtering, only the highest-scoring sentences up to this cap
     * survive — the cap is a ceiling, not a target.
     */
    public int getMaxSentences() {
        return maxSentences;
    }

    /**
     * Parses a level name ({@code "low"}, {@code "balanced"}, {@code "aggressive"},
     * case-insensitive). Blank or null values default to {@link #BALANCED};
     * unknown values throw {@link IllegalArgumentException}.
     */
    public static CompressionLevel from(String value) {
        if (value == null || value.isBlank()) {
            return BALANCED;
        }
        return CompressionLevel.valueOf(value.trim().toUpperCase());
    }
}
