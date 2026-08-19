package com.tokendiet.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Evaluation-mode result comparing answers produced from the original and the
 * compressed context for the same question (returned when the ask request has
 * {@code evaluate: true}).
 *
 * <p>Both runs use the same retrieved context; only the compression step
 * differs. Latency values are measured in milliseconds from real
 * {@code System.nanoTime()} timings — never simulated.
 *
 * <p>{@code answerSimilarity} is an {@code experimental} heuristic (content-token
 * Jaccard, 0-100) and must be presented as such: it is not a claim that the two
 * answers are identical or equally good.
 *
 * @param originalAnswer             LLM answer grounded in the full, uncompressed context
 * @param compressedAnswer           LLM answer grounded in the Token-Diet compressed context
 * @param originalTokenCount         tokens in the retrieved context (identical for both runs)
 * @param compressedTokenCount       tokens after Token-Diet compression
 * @param tokensSaved                originalTokenCount - compressedTokenCount
 * @param compressionPercentage      percent of tokens removed (0-100)
 * @param latencyWithoutCompressionMs retrieval + LLM on the full context
 * @param latencyWithCompressionMs   retrieval + compression + LLM on the compressed context
 * @param latencyDifferenceMs        latencyWithCompressionMs - latencyWithoutCompressionMs
 * @param answerSimilarity           experimental content-token Jaccard similarity (0-100)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record EvaluationResult(
        String originalAnswer,
        String compressedAnswer,
        int originalTokenCount,
        int compressedTokenCount,
        int tokensSaved,
        double compressionPercentage,
        long latencyWithoutCompressionMs,
        long latencyWithCompressionMs,
        long latencyDifferenceMs,
        double answerSimilarity) {
}
