package com.tokendiet.model.dto;

/**
 * Request body for POST /api/search.
 *
 * @param query the user's question
 * @param topK  number of top results to return; defaults to 5 when null
 */
public record SearchRequest(String query, Integer topK) {
}
