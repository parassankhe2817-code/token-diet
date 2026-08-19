package com.tokendiet.model;

/**
 * A single chunk of a {@link Document}, produced by the chunking service.
 *
 * @param id         unique chunk identifier
 * @param documentId id of the source document
 * @param index      zero-based position of the chunk within the document
 * @param content    chunk text
 */
public record DocumentChunk(
        String id,
        String documentId,
        int index,
        String content) {
}
