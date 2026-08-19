package com.tokendiet.model.dto;

import java.util.List;

/**
 * Response body for POST /api/search.
 *
 * @param results ranked chunks, most similar first
 */
public record SearchResponse(List<SearchResult> results) {
}
