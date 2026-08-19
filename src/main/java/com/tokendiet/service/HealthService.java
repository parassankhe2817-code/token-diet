package com.tokendiet.service;

import com.tokendiet.config.AppProperties;
import com.tokendiet.model.dto.HealthResponse;
import org.springframework.stereotype.Service;

@Service
public class HealthService {

    private final AppProperties appProperties;

    public HealthService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public HealthResponse getHealth() {
        return new HealthResponse(
                "UP",
                "token-diet",
                appProperties.getLlm().getModel(),
                appProperties.getTokens().getModel() + " (BPE)"
        );
    }
}
