package com.tokendiet.compression;

import java.util.List;

/**
 * Ranks how relevant a sentence is to the user's query.
 *
 * <p>The ranking strategy is pluggable: swap the active implementation to use
 * BM25, embedding similarity, a cross-encoder, or any other strategy without
 * touching {@code TokenCompressionService}. The default is
 * {@link Bm25SentenceScorer}.
 */
public interface SentenceScorer {

    /**
     * Scores {@code sentence} against {@code query}. Higher means more
     * relevant. {@code corpus} is the full set of candidate sentences, used
     * by corpus-dependent strategies (e.g. BM25 IDF).
     */
    double score(String query, String sentence, List<String> corpus);
}
