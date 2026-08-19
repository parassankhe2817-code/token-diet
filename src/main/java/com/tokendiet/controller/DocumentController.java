package com.tokendiet.controller;

import com.tokendiet.model.Document;
import com.tokendiet.model.dto.DocumentUploadResponse;
import com.tokendiet.service.DocumentService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * Uploads a text-based document. The document is stored and split into
     * chunks; the response reports how many chunks were created.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentUploadResponse upload(@RequestParam("file") MultipartFile file) {
        return documentService.upload(file);
    }

    /**
     * Ingests raw text directly.
     */
    @PostMapping(value = "/text", consumes = MediaType.APPLICATION_JSON_VALUE)
    public DocumentUploadResponse uploadText(@RequestBody Map<String, String> body) {
        String filename = body.getOrDefault("filename", "custom_notes.txt");
        String content = body.getOrDefault("content", "");
        return documentService.uploadText(filename, content);
    }

    /**
     * Lists all indexed documents.
     */
    @GetMapping
    public List<Document> list() {
        return documentService.listDocuments();
    }

    /**
     * Clears all indexed documents and vector embeddings.
     */
    @DeleteMapping
    public Map<String, String> clear() {
        documentService.clearAll();
        return Map.of("status", "cleared");
    }
}
