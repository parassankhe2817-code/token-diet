package com.tokendiet.vectorstore;

import java.util.List;

/**
 * Vector database abstraction. Implementations store chunk embeddings and
 * return the entries most similar to a query vector.
 *
 * <p>Swap the backing store (in-memory today, Pinecone/Weaviate/pgvector
 * later) by providing a new implementation — no other code changes.
 */
public interface VectorStore {

    /** Stores (or replaces) the embedding for {@code id}. */
    void add(String id, float[] vector);

    /**
     * Returns up to {@code topK} stored entries ranked by similarity to
     * {@code queryVector}, most similar first.
     */
    List<ScoredMatch> search(float[] queryVector, int topK);

    /** Clears all stored vectors. */
    default void clear() {}

    /** Returns count of stored vectors. */
    default int size() {
        return 0;
    }

    /** A stored entry and its similarity score to the query vector. */
    record ScoredMatch(String id, float score) {
    }
}
