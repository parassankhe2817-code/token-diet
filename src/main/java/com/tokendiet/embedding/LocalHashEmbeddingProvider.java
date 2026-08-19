package com.tokendiet.embedding;

import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Deterministic, fully offline embedding provider based on hashed word and
 * character trigram features.
 *
 * <p>No external calls and no API key required — keeps the RAG pipeline
 * self-contained until a real embedding model is plugged in through
 * {@link EmbeddingProvider}. Deterministic across runs, so vectors and
 * similarity scores are stable and testable.
 */
@Component
public class LocalHashEmbeddingProvider implements EmbeddingProvider {

    public static final int DIMENSIONS = 384;

    @Override
    public float[] embed(String text) {
        float[] vector = new float[DIMENSIONS];
        if (text == null || text.isBlank()) {
            return vector;
        }

        String normalized = text.toLowerCase(Locale.ROOT);
        for (String word : normalized.split("\\s+")) {
            addFeature(vector, word);
            for (int i = 0; i <= word.length() - 3; i++) {
                addFeature(vector, word.substring(i, i + 3));
            }
        }
        normalize(vector);
        return vector;
    }

    private void addFeature(float[] vector, String feature) {
        int hash = feature.hashCode() & 0x7fffffff;
        vector[hash % vector.length] += 1f;
    }

    private void normalize(float[] vector) {
        double sumSquares = 0;
        for (float v : vector) {
            sumSquares += v * v;
        }
        if (sumSquares == 0) {
            return;
        }
        double norm = Math.sqrt(sumSquares);
        for (int i = 0; i < vector.length; i++) {
            vector[i] = (float) (vector[i] / norm);
        }
    }

    @Override
    public int dimensions() {
        return DIMENSIONS;
    }
}
