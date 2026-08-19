package com.tokendiet.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record HealthResponse(
        String status,
        String service,
        String llmModel,
        String tokenizerModel) {

    public HealthResponse(String status, String service) {
        this(status, service, null, null);
    }
}
