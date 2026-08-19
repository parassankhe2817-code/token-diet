package com.tokendiet.service;

import com.tokendiet.embedding.EmbeddingProvider;
import com.tokendiet.exception.ApiException;
import com.tokendiet.model.Document;
import com.tokendiet.model.DocumentChunk;
import com.tokendiet.model.dto.DocumentUploadResponse;
import com.tokendiet.repository.DocumentRepository;
import com.tokendiet.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Orchestrates document ingestion: validates the upload, extracts text,
 * splits it into chunks and stores everything.
 */
@Service
public class DocumentService {

    private static final Set<String> BINARY_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/zip",
            "application/gzip",
            "application/x-tar",
            "application/x-7z-compressed",
            "application/x-rar-compressed",
            "application/msword",
            "application/vnd.ms-excel",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    );

    private final DocumentRepository documentRepository;
    private final DocumentChunkingService chunkingService;
    private final EmbeddingProvider embeddingProvider;
    private final VectorStore vectorStore;

    public DocumentService(DocumentRepository documentRepository,
                           DocumentChunkingService chunkingService,
                           EmbeddingProvider embeddingProvider,
                           VectorStore vectorStore) {
        this.documentRepository = documentRepository;
        this.chunkingService = chunkingService;
        this.embeddingProvider = embeddingProvider;
        this.vectorStore = vectorStore;
    }

    public DocumentUploadResponse upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No file provided or file is empty");
        }
        validateTextDocument(file);

        String text;
        try {
            text = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read uploaded file");
        }
        if (text.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Document contains no extractable text");
        }

        return ingest(file.getOriginalFilename(), file.getContentType(), text);
    }

    public DocumentUploadResponse uploadText(String filename, String text) {
        if (text == null || text.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Document contains no extractable text");
        }
        return ingest(filename != null && !filename.isBlank() ? filename : "document.txt", "text/plain", text);
    }

    public List<Document> listDocuments() {
        return documentRepository.findAll();
    }

    public void clearAll() {
        documentRepository.clear();
        vectorStore.clear();
    }

    private DocumentUploadResponse ingest(String filename, String contentType, String text) {
        String documentId = UUID.randomUUID().toString();
        Document document = new Document(
                documentId,
                filename != null ? filename : "document.txt",
                contentType != null ? contentType : "text/plain",
                text,
                Instant.now()
        );
        documentRepository.save(document);

        List<String> chunks = chunkingService.chunk(text);
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = new DocumentChunk(
                    UUID.randomUUID().toString(),
                    documentId,
                    i,
                    chunks.get(i)
            );
            documentRepository.saveChunk(chunk);
            // Generate and store the embedding so the chunk is searchable.
            vectorStore.add(chunk.id(), embeddingProvider.embed(chunk.content()));
        }

        return new DocumentUploadResponse(
                documentId,
                document.filename(),
                document.contentType(),
                text.length(),
                chunks.size()
        );
    }

    private void validateTextDocument(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || contentType.isBlank()) {
            return; // cannot tell; accept and try decoding as text
        }
        String type = contentType.toLowerCase(Locale.ROOT);
        boolean binary = type.startsWith("image/")
                || type.startsWith("video/")
                || type.startsWith("audio/")
                || BINARY_CONTENT_TYPES.contains(type);
        if (binary) {
            throw new ApiException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Only text-based documents are supported (received " + contentType + ")"
            );
        }
    }
}
