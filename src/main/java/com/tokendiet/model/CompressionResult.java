package com.tokendiet.model;

import java.util.List;

/**
 * Result of sentence-level context compression.
 *
 * <p>Compression works at the sentence level only: individual sentences are
 * kept verbatim and re-joined in their original order, so no words are
 * altered or dropped mid-sentence.
 *
 * @param originalContext      the full context as provided (chunks joined)
 * @param compressedContext    kept sentences, in original order
 * @param originalTokenCount   tokens in the original context, counted with the
 *                             configured model's tokenizer
 * @param compressedTokenCount tokens in the compressed context, counted with the
 *                             configured model's tokenizer
 * @param tokensSaved          originalTokenCount - compressedTokenCount
 * @param compressionPercentage percent of tokens removed (0-100); 0 when the
 *                             original context has 0 tokens
 * @param removedSentences     sentences dropped (low relevance or redundant), original order
 * @param keptSentences        sentences kept, original order
 * @param sentenceEvaluations  detailed sentence evaluations including BM25 score and drop reason
 */
public record CompressionResult(
        String originalContext,
        String compressedContext,
        int originalTokenCount,
        int compressedTokenCount,
        int tokensSaved,
        double compressionPercentage,
        List<String> removedSentences,
        List<String> keptSentences,
        List<SentenceEvaluation> sentenceEvaluations) {

    public CompressionResult(
            String originalContext,
            String compressedContext,
            int originalTokenCount,
            int compressedTokenCount,
            int tokensSaved,
            double compressionPercentage,
            List<String> removedSentences,
            List<String> keptSentences) {
        this(originalContext, compressedContext, originalTokenCount, compressedTokenCount,
                tokensSaved, compressionPercentage, removedSentences, keptSentences, List.of());
    }
}
