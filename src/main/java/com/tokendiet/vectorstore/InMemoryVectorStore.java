package com.tokendiet.vectorstore;

import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory {@link VectorStore} using cosine similarity.
 *
 * <p>Vectors are L2-normalized by the embedding provider, so cosine similarity
 * reduces to the dot product. Entries with non-positive similarity are
 * excluded from results.
 */
@Repository
public class InMemoryVectorStore implements VectorStore {

    private final Map<String, float[]> vectors = new ConcurrentHashMap<>();

    @Override
    public void add(String id, float[] vector) {
        vectors.put(id, vector);
    }

    @Override
    public List<ScoredMatch> search(float[] queryVector, int topK) {
        return vectors.entrySet().stream()
                .map(e -> new ScoredMatch(e.getKey(), cosine(e.getValue(), queryVector)))
                .filter(m -> m.score() > 0)
                .sorted(Comparator.comparingDouble(ScoredMatch::score).reversed())
                .limit(topK)
                .toList();
    }

    @Override
    public void clear() {
        vectors.clear();
    }

    @Override
    public int size() {
        return vectors.size();
    }

    private static float cosine(float[] a, float[] b) {
        float dot = 0;
        int n = Math.min(a.length, b.length);
        for (int i = 0; i < n; i++) {
            dot += a[i] * b[i];
        }
        return dot;
    }
}
