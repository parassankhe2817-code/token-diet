package com.tokendiet.service;

import com.tokendiet.config.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentChunkingServiceTest {

    private AppProperties appProperties;
    private DocumentChunkingService chunkingService;

    @BeforeEach
    void setUp() {
        appProperties = new AppProperties();
        appProperties.getChunking().setMaxChunkSize(100);
        chunkingService = new DocumentChunkingService(appProperties);
    }

    @Test
    void blankOrNullTextProducesNoChunks() {
        assertThat(chunkingService.chunk("   \n\n  ")).isEmpty();
        assertThat(chunkingService.chunk(null)).isEmpty();
    }

    @Test
    void shortTextProducesSingleChunk() {
        assertThat(chunkingService.chunk("Hello world")).containsExactly("Hello world");
    }

    @Test
    void longTextIsSplitIntoChunksWithinMaxSize() {
        List<String> chunks = chunkingService.chunk("a".repeat(250));
        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks).allSatisfy(c -> assertThat(c.length()).isLessThanOrEqualTo(100));
    }

    @Test
    void paragraphsAreKeptIntactWhenTheyDoNotFitTogether() {
        appProperties.getChunking().setMaxChunkSize(30);
        String text = "First paragraph.\n\nSecond paragraph.";
        assertThat(chunkingService.chunk(text))
                .containsExactly("First paragraph.", "Second paragraph.");
    }

    @Test
    void smallParagraphsArePackedIntoChunksUpToMaxSize() {
        String text = "a\n\nb\n\nc";
        assertThat(chunkingService.chunk(text)).containsExactly("a b c");
    }

    @Test
    void oversizedParagraphIsSplitOnWordBoundaries() {
        String text = "word ".repeat(40).trim(); // 200 chars, max 100
        List<String> chunks = chunkingService.chunk(text);
        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks).allSatisfy(c -> {
            assertThat(c.length()).isLessThanOrEqualTo(100);
            assertThat(c).doesNotContain("  ");
            assertThat(c).doesNotStartWith(" ");
        });
    }

    @Test
    void singleWordLongerThanMaxIsHardSplit() {
        List<String> chunks = chunkingService.chunk("x".repeat(250));
        assertThat(chunks).hasSize(3);
        assertThat(chunks).allSatisfy(c -> assertThat(c.length()).isLessThanOrEqualTo(100));
    }
}
