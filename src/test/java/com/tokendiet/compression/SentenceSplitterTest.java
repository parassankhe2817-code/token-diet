package com.tokendiet.compression;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SentenceSplitterTest {

    private final SentenceSplitter splitter = new SentenceSplitter();

    @Test
    void splitsMultipleSentences() {
        assertThat(splitter.split("First sentence. Second one! Third?"))
                .containsExactly("First sentence.", "Second one!", "Third?");
    }

    @Test
    void keepsSingleSentenceIntact() {
        assertThat(splitter.split("Hello world")).containsExactly("Hello world");
    }

    @Test
    void doesNotSplitCommonAbbreviations() {
        assertThat(splitter.split("Dr. Smith and Mr. Jones arrived."))
                .containsExactly("Dr. Smith and Mr. Jones arrived.");
    }

    @Test
    void handlesLineBreaks() {
        assertThat(splitter.split("One.\nTwo.\n\nThree."))
                .containsExactly("One.", "Two.", "Three.");
    }

    @Test
    void blankInputProducesNoSentences() {
        assertThat(splitter.split("   ")).isEmpty();
        assertThat(splitter.split(null)).isEmpty();
    }
}
