package com.tokendiet.vectorstore;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class InMemoryVectorStoreTest {

    private final InMemoryVectorStore store = new InMemoryVectorStore();

    @Test
    void returnsMostSimilarEntryFirst() {
        store.add("a", new float[]{1, 0});
        store.add("b", new float[]{0, 1});

        List<VectorStore.ScoredMatch> matches = store.search(new float[]{1, 0}, 5);

        // the orthogonal entry scores 0 and is excluded by the store
        assertThat(matches).hasSize(1);
        assertThat(matches.get(0).id()).isEqualTo("a");
        assertThat(matches.get(0).score()).isCloseTo(1f, within(0.0001f));
    }

    @Test
    void respectsTopK() {
        for (int i = 0; i < 10; i++) {
            store.add("c" + i, new float[]{1, i});
        }
        assertThat(store.search(new float[]{1, 0}, 3)).hasSize(3);
    }

    @Test
    void excludesEntriesWithNonPositiveSimilarity() {
        store.add("orthogonal", new float[]{0, 1});
        assertThat(store.search(new float[]{1, 0}, 5)).isEmpty();
    }

    @Test
    void searchOnEmptyStoreReturnsNothing() {
        assertThat(store.search(new float[]{1, 0}, 5)).isEmpty();
    }
}
