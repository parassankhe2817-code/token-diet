package com.tokendiet.service;

import com.tokendiet.config.AppProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TokenCounterServiceTest {

    @Test
    void defaultsToGpt4oWithO200kTokenizer() {
        TokenCounterService counter = new TokenCounterService(new AppProperties());

        assertThat(counter.getModel()).isEqualTo("gpt-4o");
        assertThat(counter.getEncodingName()).isEqualTo("o200k_base");
    }

    @Test
    void countsKnownTokensExactly() {
        TokenCounterService counter = new TokenCounterService(new AppProperties());

        assertThat(counter.countTokens("hello")).isEqualTo(1);
        assertThat(counter.countTokens("hello world")).isEqualTo(2);
        // BPE merges common sequences, so counts are neither character counts
        // nor word counts: 34 chars / 1 word -> 10 tokens, 33 chars / 5 words
        // -> 7 tokens.
        assertThat(counter.countTokens("supercalifragilisticexpialidocious")).isEqualTo(10);
        assertThat(counter.countTokens("I am learning about tokenization.")).isEqualTo(7);
    }

    @Test
    void emptyNullOrBlankTextCountsZero() {
        TokenCounterService counter = new TokenCounterService(new AppProperties());

        assertThat(counter.countTokens("")).isZero();
        assertThat(counter.countTokens(null)).isZero();
        assertThat(counter.countTokens("   \n\t ")).isZero();
    }

    @Test
    void knownOpenAiModelsMapToTheirTokenizer() {
        assertThat(encodingFor("gpt-3.5-turbo")).isEqualTo("cl100k_base");
        assertThat(encodingFor("gpt-4")).isEqualTo("cl100k_base");
        assertThat(encodingFor("gpt-4o")).isEqualTo("o200k_base");
        assertThat(encodingFor("text-embedding-3-small")).isEqualTo("cl100k_base");
    }

    @Test
    void unknownOrBlankModelFallsBackToO200k() {
        assertThat(encodingFor("my-future-model")).isEqualTo("o200k_base");
        assertThat(encodingFor("  ")).isEqualTo("o200k_base");
        assertThat(encodingFor(null)).isEqualTo("o200k_base");
    }

    @Test
    void multibyteTextIsTokenizedNotCharCounted() {
        TokenCounterService counter = new TokenCounterService(new AppProperties());

        // CJK: 4 UTF-16 code units -> 2 BPE tokens.
        assertThat(counter.countTokens("你好世界")).isEqualTo(2);
        // Emoji: each rocket is 2 BPE tokens regardless of UTF-16 length.
        assertThat(counter.countTokens("🚀")).isEqualTo(2);
        assertThat(counter.countTokens("🚀🚀🚀")).isEqualTo(6);
    }

    private static String encodingFor(String model) {
        AppProperties appProperties = new AppProperties();
        appProperties.getTokens().setModel(model);
        return new TokenCounterService(appProperties).getEncodingName();
    }
}
