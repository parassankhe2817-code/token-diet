package com.tokendiet.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tokendiet.model.SentenceEvaluation;

import java.util.List;

/**
 * Response body for POST /api/ask: the LLM answer plus the Token-Diet
 * compression metrics and real, measured latencies for the pipeline run.
 *
 * <p>All latency values are milliseconds measured with
 * {@code System.nanoTime()} around the actual pipeline steps — never
 * simulated. {@code latencyMs} covers the full compressed path end to end
 * and is therefore at least the sum of the granular latencies.
 *
 * @param answer                the LLM's answer, grounded in the compressed context
 * @param originalTokenCount    tokens in the retrieved context (pre-compression)
 * @param compressedTokenCount  tokens in the compressed context sent to the LLM
 * @param tokensSaved           originalTokenCount - compressedTokenCount
 * @param compressionPercentage percent of tokens removed (0-100)
 * @param latencyMs             total end-to-end pipeline latency (compressed path)
 * @param retrievalLatencyMs    latency of vector search + chunk retrieval
 * @param compressionLatencyMs  latency of the Token-Diet compression step
 * @param llmLatencyMs          latency of the LLM API call on the compressed context
 * @param comparison            with/without-compression A/B metrics, {@code null}
 *                              unless the request had {@code compare: true}
 * @param evaluation            original-vs-compressed answer evaluation, {@code null}
 *                              unless the request had {@code evaluate: true}
 * @param originalContext       full text of retrieved context (pre-compression)
 * @param compressedContext     compressed text passed to LLM
 * @param retrievedChunks       chunks retrieved by vector search with similarity scores
 * @param sentenceEvaluations   sentence-by-sentence evaluation decisions and BM25 scores
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AskResponse(
        String answer,
        int originalTokenCount,
        int compressedTokenCount,
        int tokensSaved,
        double compressionPercentage,
        long latencyMs,
        long retrievalLatencyMs,
        long compressionLatencyMs,
        long llmLatencyMs,
        ComparisonResult comparison,
        EvaluationResult evaluation,
        String originalContext,
        String compressedContext,
        List<SearchResult> retrievedChunks,
        List<SentenceEvaluation> sentenceEvaluations) {

    public AskResponse(
            String answer,
            int originalTokenCount,
            int compressedTokenCount,
            int tokensSaved,
            double compressionPercentage,
            long latencyMs,
            long retrievalLatencyMs,
            long compressionLatencyMs,
            long llmLatencyMs,
            ComparisonResult comparison) {
        this(answer, originalTokenCount, compressedTokenCount, tokensSaved,
                compressionPercentage, latencyMs, retrievalLatencyMs, compressionLatencyMs,
                llmLatencyMs, comparison, null, null, null, null, null);
    }
}
