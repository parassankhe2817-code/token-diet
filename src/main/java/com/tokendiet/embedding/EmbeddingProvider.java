package com.tokendiet.embedding;

/**
 * Produces vector embeddings for text.
 *
 * <p>The active implementation can be swapped (local hashing today, an
 * external model like OpenAI or Cohere later) without touching callers.
 */
public interface EmbeddingProvider {

    /**
     * Embeds {@code text} into a fixed-dimension, L2-normalized vector.
     * Blank text yields a zero vector.
     */
    float[] embed(String text);

    /** Dimensionality of the produced vectors. */
    int dimensions();
}
