package com.tokendiet.controller;

import com.tokendiet.compression.CompressionLevel;
import com.tokendiet.exception.ApiException;
import com.tokendiet.model.dto.AskRequest;
import com.tokendiet.model.dto.AskResponse;
import com.tokendiet.service.AskService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Question-answering endpoint running the full RAG pipeline
 * (retrieval -&gt; compression -&gt; LLM).
 */
@RestController
@RequestMapping("/api")
public class AskController {

    private final AskService askService;

    public AskController(AskService askService) {
        this.askService = askService;
    }

    @PostMapping("/ask")
    public AskResponse ask(@RequestBody AskRequest request) {
        CompressionLevel level;
        try {
            level = CompressionLevel.from(request.compressionLevel());
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Unknown compression level: " + request.compressionLevel()
                            + " (expected low, balanced or aggressive)");
        }
        return askService.ask(request.question(), Boolean.TRUE.equals(request.compare()),
                Boolean.TRUE.equals(request.evaluate()), level);
    }
}
