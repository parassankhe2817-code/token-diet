package com.tokendiet.model.dto;

/**
 * Response returned after a successful document upload.
 *
 * @param documentId  id of the stored document
 * @param filename    original file name
 * @param contentType MIME type of the uploaded file
 * @param charCount   number of characters in the extracted text
 * @param chunkCount  number of chunks the document was split into
 */
public record DocumentUploadResponse(
        String documentId,
        String filename,
        String contentType,
        int charCount,
        int chunkCount) {
}
