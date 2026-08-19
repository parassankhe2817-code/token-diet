package com.tokendiet.repository;

import com.tokendiet.model.Document;
import com.tokendiet.model.DocumentChunk;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory storage for documents and their chunks.
 *
 * <p>Thread-safe maps keep ingestion simple for now; swap this for a
 * persistent store (JPA/JDBC) later without touching callers.
 */
@Repository
public class DocumentRepository {

    private final Map<String, Document> documents = new ConcurrentHashMap<>();
    private final Map<String, List<DocumentChunk>> chunksByDocument = new ConcurrentHashMap<>();

    public Document save(Document document) {
        documents.put(document.id(), document);
        return document;
    }

    public Optional<Document> findById(String id) {
        return Optional.ofNullable(documents.get(id));
    }

    public List<Document> findAll() {
        return List.copyOf(documents.values());
    }

    public int count() {
        return documents.size();
    }

    public int chunkCount() {
        return chunksByDocument.values().stream().mapToInt(List::size).sum();
    }

    public void clear() {
        documents.clear();
        chunksByDocument.clear();
    }

    public DocumentChunk saveChunk(DocumentChunk chunk) {
        chunksByDocument.computeIfAbsent(chunk.documentId(), k -> new ArrayList<>()).add(chunk);
        return chunk;
    }

    public List<DocumentChunk> findChunksByDocumentId(String documentId) {
        return List.copyOf(chunksByDocument.getOrDefault(documentId, List.of()));
    }

    public Optional<DocumentChunk> findChunkById(String id) {
        return chunksByDocument.values().stream()
                .flatMap(List::stream)
                .filter(chunk -> chunk.id().equals(id))
                .findFirst();
    }
}
