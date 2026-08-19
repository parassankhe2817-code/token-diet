package com.tokendiet.model;

/**
 * Detailed evaluation of a single sentence during the Token-Diet compression process.
 *
 * @param text      the sentence text
 * @param bm25Score the BM25 relevance score against the query
 * @param kept      true if the sentence was retained in the compressed context
 * @param reason    explanation of the decision (e.g. "kept", "low_relevance", "redundant", "fallback")
 */
public record SentenceEvaluation(
        String text,
        double bm25Score,
        boolean kept,
        String reason) {
}
