package com.tokendiet.llm;

import com.tokendiet.config.AppProperties;
import com.tokendiet.exception.LlmException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Locale;

/**
 * {@link LlmClient} speaking the OpenAI-compatible chat completions protocol
 * ({@code POST {baseUrl}/chat/completions} with a Bearer token). Works with
 * OpenAI and any compatible provider (OpenRouter, Ollama, vLLM, ...).
 *
 * <p>The {@link RestClient} (base URL, timeouts) is built by configuration;
 * the API key is injected from the environment via {@code app.llm.api-key}
 * ({@code LLM_API_KEY} or {@code TOKEN_DIET_API_KEY}) and is never
 * hard-coded or exposed outside this class.
 */
@Component
public class OpenAiLlmClient implements LlmClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public OpenAiLlmClient(AppProperties appProperties, RestClient restClient) {
        AppProperties.Llm config = appProperties.getLlm();
        this.apiKey = config.getApiKey();
        this.model = config.getModel();
        this.restClient = restClient;
    }

    @Override
    public String complete(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new LlmException(
                    "LLM API key is not configured. Set the LLM_API_KEY or TOKEN_DIET_API_KEY environment variable.");
        }
        ChatCompletionRequest body = new ChatCompletionRequest(model, List.of(
                new ChatMessage("system", systemPrompt),
                new ChatMessage("user", userPrompt)));

        ChatCompletionResponse response;
        try {
            response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(ChatCompletionResponse.class);
        } catch (RestClientResponseException e) {
            throw new LlmException("LLM request failed with HTTP " + e.getStatusCode().value() + ": "
                    + truncate(e.getResponseBodyAsString()));
        } catch (ResourceAccessException e) {
            throw new LlmException("LLM API is unreachable: " + e.getMessage());
        }

        if (response == null || response.choices() == null || response.choices().isEmpty()
                || response.choices().get(0).message() == null
                || response.choices().get(0).message().content() == null
                || response.choices().get(0).message().content().isBlank()) {
            throw new LlmException("LLM returned an empty response");
        }
        return response.choices().get(0).message().content();
    }

    /** Default base URL per known provider; unknown providers fall back to OpenAI's. */
    public static String defaultBaseUrl(String provider) {
        if (provider == null) {
            return "https://api.openai.com/v1";
        }
        return switch (provider.toLowerCase(Locale.ROOT)) {
            case "ollama" -> "http://localhost:11434/v1";
            case "openrouter" -> "https://openrouter.ai/api/v1";
            default -> "https://api.openai.com/v1";
        };
    }

    private static String truncate(String text) {
        if (text == null) {
            return "";
        }
        return text.length() <= 300 ? text : text.substring(0, 300) + "...";
    }

    // ------------------------------------------------------------------
    // Wire types for the chat completions protocol (JSON via Jackson).
    // ------------------------------------------------------------------

    record ChatMessage(String role, String content) {
    }

    record ChatCompletionRequest(String model, List<ChatMessage> messages) {
    }

    record Choice(ChatMessage message) {
    }

    record ChatCompletionResponse(List<Choice> choices) {
    }
}
