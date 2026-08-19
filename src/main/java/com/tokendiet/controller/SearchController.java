package com.tokendiet.controller;

import com.tokendiet.model.dto.SearchRequest;
import com.tokendiet.model.dto.SearchResponse;
import com.tokendiet.service.RetrievalService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final RetrievalService retrievalService;

    public SearchController(RetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    /**
     * Embeds the query, performs similarity search over indexed chunks and
     * returns the top relevant chunks. No LLM call is made.
     */
    @PostMapping("/search")
    public SearchResponse search(@RequestBody SearchRequest request) {
        return retrievalService.search(request);
    }
}
