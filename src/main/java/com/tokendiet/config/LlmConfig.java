package com.tokendiet.config;

import com.tokendiet.llm.OpenAiLlmClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Builds the {@link RestClient} used for LLM API calls: base URL derived
 * from the configured provider (or an explicit {@code app.llm.base-url}),
 * plus connect/read timeouts. Kept separate from the client so tests can
 * inject their own (mock-bound) {@link RestClient}.
 */
@Configuration
public class LlmConfig {

    @Bean
    public RestClient llmRestClient(AppProperties appProperties) {
        AppProperties.Llm config = appProperties.getLlm();
        String baseUrl = config.getBaseUrl() == null || config.getBaseUrl().isBlank()
                ? OpenAiLlmClient.defaultBaseUrl(config.getProvider())
                : config.getBaseUrl();
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory(config.getTimeoutSeconds()))
                .build();
    }

    private static ClientHttpRequestFactory requestFactory(int timeoutSeconds) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        Duration timeout = Duration.ofSeconds(Math.max(1, timeoutSeconds));
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return factory;
    }
}
