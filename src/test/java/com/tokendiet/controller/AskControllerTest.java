package com.tokendiet.controller;

import com.jayway.jsonpath.JsonPath;
import com.tokendiet.llm.LlmClient;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LlmClient llmClient;

    @Test
    void askRunsFullPipelineAndReturnsMetrics() throws Exception {
        when(llmClient.complete(anyString(), anyString()))
                .thenReturn("Refunds are allowed within 30 days of purchase.");

        String content = "The refund policy allows full refunds within 30 days of purchase. "
                + "Shipping is free for orders over fifty dollars. "
                + "The weather forecast predicts rain tomorrow.";
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile("file", "policy.txt", "text/plain", content.getBytes())))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the refund policy?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Refunds are allowed within 30 days of purchase."))
                .andExpect(jsonPath("$.originalTokenCount").isNumber())
                .andExpect(jsonPath("$.compressedTokenCount").isNumber())
                .andExpect(jsonPath("$.tokensSaved").isNumber())
                .andExpect(jsonPath("$.compressionPercentage").isNumber())
                .andExpect(jsonPath("$.latencyMs").isNumber())
                .andExpect(jsonPath("$.retrievalLatencyMs").isNumber())
                .andExpect(jsonPath("$.compressionLatencyMs").isNumber())
                .andExpect(jsonPath("$.llmLatencyMs").isNumber())
                .andExpect(jsonPath("$.comparison").doesNotExist())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        int original = JsonPath.read(body, "$.originalTokenCount");
        int compressed = JsonPath.read(body, "$.compressedTokenCount");
        int saved = JsonPath.read(body, "$.tokensSaved");
        double percentage = JsonPath.read(body, "$.compressionPercentage");
        long latencyMs = ((Number) JsonPath.read(body, "$.latencyMs")).longValue();
        long retrievalMs = ((Number) JsonPath.read(body, "$.retrievalLatencyMs")).longValue();
        long compressionMs = ((Number) JsonPath.read(body, "$.compressionLatencyMs")).longValue();
        long llmMs = ((Number) JsonPath.read(body, "$.llmLatencyMs")).longValue();
        assertThat(original).isPositive();
        assertThat(compressed).isPositive();
        assertThat(compressed).isLessThan(original);
        assertThat(saved).isEqualTo(original - compressed);
        assertThat(percentage).isGreaterThan(0).isLessThanOrEqualTo(100);
        // Real measured latencies: each step is timed, and the total covers
        // the whole compressed path, so it is at least the sum of its parts.
        assertThat(retrievalMs).isGreaterThanOrEqualTo(0);
        assertThat(compressionMs).isGreaterThanOrEqualTo(0);
        assertThat(llmMs).isGreaterThanOrEqualTo(0);
        assertThat(latencyMs).isGreaterThanOrEqualTo(retrievalMs + compressionMs + llmMs);
    }

    @Test
    void compareModeReturnsRealComparisonMetrics() throws Exception {
        when(llmClient.complete(anyString(), anyString())).thenReturn("answer");

        String content = "The refund policy allows full refunds within 30 days of purchase. "
                + "Shipping is free for orders over fifty dollars. "
                + "The weather forecast predicts rain tomorrow.";
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile("file", "policy.txt", "text/plain", content.getBytes())))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the refund policy?\",\"compare\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("answer"))
                .andExpect(jsonPath("$.comparison.originalTokenCount").isNumber())
                .andExpect(jsonPath("$.comparison.compressedTokenCount").isNumber())
                .andExpect(jsonPath("$.comparison.tokensSaved").isNumber())
                .andExpect(jsonPath("$.comparison.compressionPercentage").isNumber())
                .andExpect(jsonPath("$.comparison.latencyWithoutCompressionMs").isNumber())
                .andExpect(jsonPath("$.comparison.latencyWithCompressionMs").isNumber())
                .andExpect(jsonPath("$.comparison.latencyDifferenceMs").isNumber())
                .andReturn();

        // Two real LLM calls happened: first on the compressed context, then
        // on the full uncompressed context.
        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(llmClient, times(2)).complete(anyString(), userPrompt.capture());
        assertThat(userPrompt.getAllValues()).hasSize(2);
        assertThat(userPrompt.getAllValues().get(0))
                .contains("The refund policy allows full refunds within 30 days of purchase.")
                .doesNotContain("rain tomorrow");
        assertThat(userPrompt.getAllValues().get(1))
                .contains("rain tomorrow")
                .contains("fifty dollars");

        String body = result.getResponse().getContentAsString();
        int original = JsonPath.read(body, "$.comparison.originalTokenCount");
        int compressed = JsonPath.read(body, "$.comparison.compressedTokenCount");
        int saved = JsonPath.read(body, "$.comparison.tokensSaved");
        double percentage = JsonPath.read(body, "$.comparison.compressionPercentage");
        long without = ((Number) JsonPath.read(body, "$.comparison.latencyWithoutCompressionMs")).longValue();
        long with = ((Number) JsonPath.read(body, "$.comparison.latencyWithCompressionMs")).longValue();
        long diff = ((Number) JsonPath.read(body, "$.comparison.latencyDifferenceMs")).longValue();

        assertThat(original).isPositive();
        assertThat(compressed).isPositive();
        assertThat(compressed).isLessThan(original);
        assertThat(saved).isEqualTo(original - compressed);
        assertThat(percentage).isGreaterThan(0).isLessThanOrEqualTo(100);
        assertThat(without).isGreaterThanOrEqualTo(0);
        assertThat(with).isGreaterThanOrEqualTo(0);
        assertThat(diff).isEqualTo(with - without);
    }

    @Test
    void llmReceivesCompressedContextNotRawChunks() throws Exception {
        when(llmClient.complete(anyString(), anyString())).thenReturn("answer");

        String content = "The refund policy allows full refunds within 30 days of purchase. "
                + "The weather forecast predicts rain tomorrow.";
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile("file", "policy.txt", "text/plain", content.getBytes())))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"refund policy\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<String> systemPrompt = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(llmClient).complete(systemPrompt.capture(), userPrompt.capture());

        assertThat(systemPrompt.getValue()).containsIgnoringCase("context");
        // The relevant sentence survives compression and reaches the LLM...
        assertThat(userPrompt.getValue())
                .contains("The refund policy allows full refunds within 30 days of purchase.");
        // ...while the irrelevant sentence is compressed away.
        assertThat(userPrompt.getValue()).doesNotContain("rain tomorrow");
        // The API key must never appear in anything sent to or returned from the LLM layer.
        assertThat(systemPrompt.getValue() + userPrompt.getValue()).doesNotContain("sk-", "Bearer");
    }

    @Test
    void unknownCompressionLevelIsRejected() throws Exception {
        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"refund policy\",\"compressionLevel\":\"extreme\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void compressionLevelIsAcceptedAndApplied() throws Exception {
        when(llmClient.complete(anyString(), anyString())).thenReturn("answer");

        String content = "The refund policy allows full refunds within 30 days of purchase. "
                + "Shipping is free for orders over fifty dollars. "
                + "The weather forecast predicts rain tomorrow.";
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile("file", "policy.txt", "text/plain", content.getBytes())))
                .andExpect(status().isOk());

        // Aggressive drops the unrelated "shipping"/"weather" sentences too.
        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the refund policy?\",\"compressionLevel\":\"aggressive\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("answer"))
                .andExpect(jsonPath("$.compressionPercentage").isNumber());

        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(llmClient).complete(anyString(), userPrompt.capture());
        assertThat(userPrompt.getValue())
                .contains("The refund policy allows full refunds within 30 days of purchase.")
                .doesNotContain("rain tomorrow", "fifty dollars");
    }

    @Test
    void evaluationModeReturnsBothAnswersWithExperimentalMetrics() throws Exception {
        when(llmClient.complete(anyString(), anyString()))
                .thenAnswer(inv -> inv.getArgument(1, String.class).contains("rain tomorrow")
                        ? "Full-context answer that also mentions shipping terms."
                        : "Compressed-context answer focused purely on refunds.");

        String content = "The refund policy allows full refunds within 30 days of purchase. "
                + "Shipping is free for orders over fifty dollars. "
                + "The weather forecast predicts rain tomorrow.";
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile("file", "policy.txt", "text/plain", content.getBytes())))
                .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the refund policy?\",\"evaluate\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Compressed-context answer focused purely on refunds."))
                .andExpect(jsonPath("$.evaluation.originalAnswer")
                        .value("Full-context answer that also mentions shipping terms."))
                .andExpect(jsonPath("$.evaluation.compressedAnswer")
                        .value("Compressed-context answer focused purely on refunds."))
                .andExpect(jsonPath("$.evaluation.originalTokenCount").isNumber())
                .andExpect(jsonPath("$.evaluation.compressedTokenCount").isNumber())
                .andExpect(jsonPath("$.evaluation.tokensSaved").isNumber())
                .andExpect(jsonPath("$.evaluation.compressionPercentage").isNumber())
                .andExpect(jsonPath("$.evaluation.latencyWithoutCompressionMs").isNumber())
                .andExpect(jsonPath("$.evaluation.latencyWithCompressionMs").isNumber())
                .andExpect(jsonPath("$.evaluation.latencyDifferenceMs").isNumber())
                .andExpect(jsonPath("$.evaluation.answerSimilarity").isNumber())
                .andReturn();

        // Two real LLM calls happened: compressed context first, then the full context.
        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(llmClient, times(2)).complete(anyString(), userPrompt.capture());
        assertThat(userPrompt.getAllValues().get(0)).doesNotContain("rain tomorrow");
        assertThat(userPrompt.getAllValues().get(1)).contains("rain tomorrow", "fifty dollars");

        String body = result.getResponse().getContentAsString();
        double similarity = JsonPath.read(body, "$.evaluation.answerSimilarity");
        assertThat(similarity).isBetween(0.0, 100.0);
    }

    @Test
    void blankQuestionIsRejected() throws Exception {
        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformedBodyIsRejectedWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not valid json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void answerWithNoIndexedDocumentsStillReturnsMetrics() throws Exception {
        when(llmClient.complete(anyString(), anyString())).thenReturn("I don't know.");

        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the refund policy?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("I don't know."))
                .andExpect(jsonPath("$.originalTokenCount").value(0))
                .andExpect(jsonPath("$.compressedTokenCount").value(0))
                .andExpect(jsonPath("$.tokensSaved").value(0))
                .andExpect(jsonPath("$.compressionPercentage").value(0));
    }
}
