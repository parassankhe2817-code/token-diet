package com.tokendiet.model;

import java.time.Instant;

/**
 * A text document uploaded to Token-Diet.
 *
 * @param id          unique identifier
 * @param filename    original file name
 * @param contentType MIME type reported by the client
 * @param content     extracted text
 * @param createdAt   upload timestamp
 */
public record Document(
        String id,
        String filename,
        String contentType,
        String content,
        Instant createdAt) {
}
