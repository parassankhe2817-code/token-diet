package com.tokendiet.model.dto;

/**
 * A/B comparison of the pipeline with and without Token-Diet compression
 * (returned when the ask request has {@code compare: true}).
 *
 * <p>Both runs use the same retrieved context; only the compression step
 * differs. All latency values are measured in milliseconds from real
 * {@code System.nanoTime()} timings — never simulated.
 *
 * @param originalTokenCount           tokens in the retrieved context (identical for both runs)
 * @param compressedTokenCount         tokens after Token-Diet compression
 * @param tokensSaved                  originalTokenCount - compressedTokenCount
 * @param compressionPercentage        percent of tokens removed (0-100)
 * @param latencyWithoutCompressionMs  retrieval + LLM on the full context
 * @param latencyWithCompressionMs     retrieval + compression + LLM on the compressed context
 * @param latencyDifferenceMs          latencyWithCompressionMs - latencyWithoutCompressionMs
 *                                     (negative means compression made the pipeline faster)
 */
public record ComparisonResult(
        int originalTokenCount,
        int compressedTokenCount,
        int tokensSaved,
        double compressionPercentage,
        long latencyWithoutCompressionMs,
        long latencyWithCompressionMs,
        long latencyDifferenceMs) {
}
