package com.tokendiet.model.dto;

/**
 * A single relevant chunk returned by the search endpoint.
 *
 * @param chunkId         id of the matching chunk
 * @param documentName    name of the source document
 * @param text            chunk text
 * @param similarityScore similarity between the query and the chunk (0-1)
 */
public record SearchResult(
        String chunkId,
        String documentName,
        String text,
        double similarityScore) {
}
