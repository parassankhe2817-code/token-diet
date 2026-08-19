package com.tokendiet.embedding;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LocalHashEmbeddingProviderTest {

    private final LocalHashEmbeddingProvider provider = new LocalHashEmbeddingProvider();

    @Test
    void embeddingIsDeterministic() {
        assertThat(provider.embed("the refund policy")).containsExactly(provider.embed("the refund policy"));
    }

    @Test
    void similarTextsAreCloserThanUnrelatedTexts() {
        float[] refundA = provider.embed("What is the refund policy?");
        float[] refundB = provider.embed("The refund policy is described in this document.");
        float[] weather = provider.embed("The weather is nice today in the park.");

        assertThat(cosine(refundA, refundB)).isGreaterThan(cosine(refundA, weather));
    }

    @Test
    void blankTextYieldsZeroVector() {
        assertThat(provider.embed("   ")).containsOnly(0f);
        assertThat(provider.embed(null)).containsOnly(0f);
    }

    @Test
    void vectorsAreL2Normalized() {
        float[] vector = provider.embed("a sentence with several words inside");
        double normSquared = 0;
        for (float v : vector) {
            normSquared += v * v;
        }
        assertThat(Math.sqrt(normSquared)).isCloseTo(1.0, org.assertj.core.data.Offset.offset(1e-4));
    }

    private static double cosine(float[] a, float[] b) {
        double dot = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
        }
        return dot;
    }
}
