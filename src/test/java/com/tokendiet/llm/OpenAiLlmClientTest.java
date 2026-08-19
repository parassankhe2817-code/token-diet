package com.tokendiet.llm;

import com.tokendiet.config.AppProperties;
import com.tokendiet.exception.LlmException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

class OpenAiLlmClientTest {

    private static AppProperties properties(String apiKey, String model, String baseUrl, String provider) {
        AppProperties appProperties = new AppProperties();
        appProperties.getLlm().setApiKey(apiKey);
        appProperties.getLlm().setModel(model);
        appProperties.getLlm().setBaseUrl(baseUrl);
        appProperties.getLlm().setProvider(provider);
        return appProperties;
    }

    private static OpenAiLlmClient clientBoundToMock(AppProperties props, String baseUrl,
                                                     MockRestServiceServer[] serverRef) {
        RestClient.Builder builder = RestClient.builder().baseUrl(baseUrl);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        serverRef[0] = server;
        return new OpenAiLlmClient(props, builder.build());
    }

    @Test
    void sendsBearerTokenAndGroundedPromptAndReturnsAnswer() {
        AppProperties props = properties("sk-test-key", "gpt-4o-mini", "https://llm.example.com/v1", "openai");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://llm.example.com/v1", serverRef);
        MockRestServiceServer server = serverRef[0];

        server.expect(once(), requestTo("https://llm.example.com/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer sk-test-key"))
                .andExpect(jsonPath("$.model").value("gpt-4o-mini"))
                .andExpect(jsonPath("$.messages[0].role").value("system"))
                .andExpect(jsonPath("$.messages[0].content").value(org.hamcrest.Matchers.containsString("context")))
                .andExpect(jsonPath("$.messages[1].role").value("user"))
                .andRespond(withSuccess(
                        "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"Here is the answer.\"}}]}",
                        MediaType.APPLICATION_JSON));

        String answer = client.complete("Use only the context.", "Context: ... Question: ...");

        assertThat(answer).isEqualTo("Here is the answer.");
        server.verify();
    }

    @Test
    void missingApiKeyThrowsLlmExceptionWithoutCalling() {
        AppProperties props = properties("", "gpt-4o-mini", "https://llm.example.com/v1", "openai");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://llm.example.com/v1", serverRef);

        assertThatThrownBy(() -> client.complete("system", "user"))
                .isInstanceOf(LlmException.class)
                .hasMessageContaining("API key");
        serverRef[0].verify();
    }

    @Test
    void emptyUpstreamResponseThrowsLlmException() {
        AppProperties props = properties("sk-test-key", "gpt-4o-mini", "https://llm.example.com/v1", "openai");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://llm.example.com/v1", serverRef);
        MockRestServiceServer server = serverRef[0];

        server.expect(once(), requestTo("https://llm.example.com/v1/chat/completions"))
                .andRespond(withSuccess("{\"choices\":[]}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.complete("system", "user"))
                .isInstanceOf(LlmException.class)
                .hasMessageContaining("empty");
        server.verify();
    }

    @Test
    void upstreamHttpErrorIsWrappedAsLlmException() {
        AppProperties props = properties("sk-test-key", "gpt-4o-mini", "https://llm.example.com/v1", "openai");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://llm.example.com/v1", serverRef);
        MockRestServiceServer server = serverRef[0];

        server.expect(once(), requestTo("https://llm.example.com/v1/chat/completions"))
                .andRespond(withUnauthorizedRequest());

        assertThatThrownBy(() -> client.complete("system", "user"))
                .isInstanceOf(LlmException.class)
                .hasMessageContaining("401");
        server.verify();
    }

    @Test
    void upstreamServerErrorIsWrappedAsLlmException() {
        AppProperties props = properties("sk-test-key", "gpt-4o-mini", "https://llm.example.com/v1", "openai");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://llm.example.com/v1", serverRef);
        MockRestServiceServer server = serverRef[0];

        server.expect(once(), requestTo("https://llm.example.com/v1/chat/completions"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.complete("system", "user"))
                .isInstanceOf(LlmException.class)
                .hasMessageContaining("500");
        server.verify();
    }

    @Test
    void connectionFailureIsWrappedAsLlmException() {
        AppProperties props = properties("sk-test-key", "gpt-4o-mini", "https://llm.example.com/v1", "openai");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://llm.example.com/v1", serverRef);
        MockRestServiceServer server = serverRef[0];

        server.expect(once(), requestTo("https://llm.example.com/v1/chat/completions"))
                .andRespond(withException(new java.io.IOException("Connection refused")));

        assertThatThrownBy(() -> client.complete("system", "user"))
                .isInstanceOf(LlmException.class)
                .hasMessageContaining("unreachable");
        server.verify();
    }

    @Test
    void explicitBaseUrlWinsOverProviderDefault() {
        AppProperties props = properties("sk-test-key", "gpt-4o-mini", "https://custom.example.com/v1", "ollama");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://custom.example.com/v1", serverRef);
        MockRestServiceServer server = serverRef[0];

        server.expect(once(), requestTo("https://custom.example.com/v1/chat/completions"))
                .andRespond(withSuccess("{\"choices\":[{\"message\":{\"content\":\"hi\"}}]}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.complete("s", "u")).isEqualTo("hi");
        server.verify();
    }

    @Test
    void providerWithoutExplicitBaseUrlUsesProviderDefault() {
        AppProperties props = properties("sk-test-key", "gpt-4o-mini", "", "openrouter");
        MockRestServiceServer[] serverRef = new MockRestServiceServer[1];
        OpenAiLlmClient client = clientBoundToMock(props, "https://openrouter.ai/api/v1", serverRef);
        MockRestServiceServer server = serverRef[0];

        server.expect(once(), requestTo("https://openrouter.ai/api/v1/chat/completions"))
                .andRespond(withSuccess("{\"choices\":[{\"message\":{\"content\":\"hi\"}}]}",
                        MediaType.APPLICATION_JSON));

        assertThat(client.complete("s", "u")).isEqualTo("hi");
        server.verify();
    }
}
