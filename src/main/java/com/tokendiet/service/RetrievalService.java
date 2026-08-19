package com.tokendiet.service;

import com.tokendiet.embedding.EmbeddingProvider;
import com.tokendiet.exception.ApiException;
import com.tokendiet.model.dto.SearchRequest;
import com.tokendiet.model.dto.SearchResponse;
import com.tokendiet.model.dto.SearchResult;
import com.tokendiet.repository.DocumentRepository;
import com.tokendiet.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Retrieval part of the RAG pipeline: embeds the query, runs similarity
 * search over indexed chunks and joins the hits with their documents.
 * Nothing is sent to an LLM from here.
 */
@Service
public class RetrievalService {

    private static final int DEFAULT_TOP_K = 5;
    private static final int MAX_TOP_K = 100;

    private final EmbeddingProvider embeddingProvider;
    private final VectorStore vectorStore;
    private final DocumentRepository documentRepository;

    public RetrievalService(EmbeddingProvider embeddingProvider,
                            VectorStore vectorStore,
                            DocumentRepository documentRepository) {
        this.embeddingProvider = embeddingProvider;
        this.vectorStore = vectorStore;
        this.documentRepository = documentRepository;
    }

    public SearchResponse search(SearchRequest request) {
        String query = request.query();
        if (query == null || query.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Query must not be blank");
        }
        int topK = request.topK() != null ? request.topK() : DEFAULT_TOP_K;
        if (topK < 1 || topK > MAX_TOP_K) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "topK must be between 1 and " + MAX_TOP_K);
        }

        float[] queryVector = embeddingProvider.embed(query);
        List<VectorStore.ScoredMatch> matches = vectorStore.search(queryVector, topK);

        List<SearchResult> results = matches.stream()
                .flatMap(match -> documentRepository.findChunkById(match.id())
                        .flatMap(chunk -> documentRepository.findById(chunk.documentId())
                                .map(document -> new SearchResult(
                                        chunk.id(),
                                        document.filename(),
                                        chunk.content(),
                                        round(match.score()))))
                        .stream())
                .toList();

        return new SearchResponse(results);
    }

    private static double round(float score) {
        return Math.round(score * 10000.0) / 10000.0;
    }
}
