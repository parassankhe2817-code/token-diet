package com.tokendiet.service;

import com.tokendiet.config.AppProperties;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Splits document text into reasonably sized chunks.
 *
 * <p>Pure text in, list of chunks out — this service knows nothing about
 * storage or documents. Chunking is configurable through
 * {@code app.chunking.max-chunk-size} (characters per chunk).
 */
@Service
public class DocumentChunkingService {

    private final AppProperties appProperties;

    public DocumentChunkingService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    /**
     * Splits {@code text} into chunks of at most the configured size.
     *
     * <p>Chunks try to break on paragraph boundaries first, then on word
     * boundaries for oversized paragraphs. A single word longer than the
     * chunk size is hard-split. Blank input yields no chunks.
     */
    public List<String> chunk(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        int maxChunkSize = appProperties.getChunking().getMaxChunkSize();
        List<String> paragraphs = Arrays.stream(text.split("\\R+"))
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .toList();

        List<String> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String paragraph : paragraphs) {
            if (current.length() > 0 && current.length() + 1 + paragraph.length() > maxChunkSize) {
                chunks.add(current.toString());
                current.setLength(0);
            }
            if (paragraph.length() <= maxChunkSize) {
                appendPiece(current, paragraph);
            } else {
                if (current.length() > 0) {
                    chunks.add(current.toString());
                    current.setLength(0);
                }
                splitOversizedParagraph(paragraph, maxChunkSize, chunks);
            }
        }
        if (current.length() > 0) {
            chunks.add(current.toString());
        }
        return chunks;
    }

    private void splitOversizedParagraph(String paragraph, int maxChunkSize, List<String> chunks) {
        StringBuilder current = new StringBuilder();
        for (String word : paragraph.split("\\s+")) {
            if (current.length() > 0 && current.length() + 1 + word.length() > maxChunkSize) {
                chunks.add(current.toString());
                current.setLength(0);
            }
            if (word.length() > maxChunkSize) {
                if (current.length() > 0) {
                    chunks.add(current.toString());
                    current.setLength(0);
                }
                for (int i = 0; i < word.length(); i += maxChunkSize) {
                    chunks.add(word.substring(i, Math.min(i + maxChunkSize, word.length())));
                }
            } else {
                appendPiece(current, word);
            }
        }
        if (current.length() > 0) {
            chunks.add(current.toString());
        }
    }

    private void appendPiece(StringBuilder sb, String piece) {
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(piece);
    }
}
