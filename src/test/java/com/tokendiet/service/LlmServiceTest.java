package com.tokendiet.service;

import com.tokendiet.exception.ApiException;
import com.tokendiet.llm.LlmClient;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LlmServiceTest {

    @Test
    void buildsContextGroundedPromptAndReturnsAnswer() {
        LlmClient llmClient = mock(LlmClient.class);
        when(llmClient.complete(anyString(), anyString())).thenAnswer(inv -> inv.getArgument(1));

        LlmService service = new LlmService(llmClient);
        String answer = service.answer(
                "What is the refund policy?",
                "The refund policy allows full refunds within 30 days.");

        ArgumentCaptor<String> systemPrompt = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(llmClient).complete(systemPrompt.capture(), userPrompt.capture());

        // System prompt must ground the model in the supplied context.
        assertThat(systemPrompt.getValue())
                .containsIgnoringCase("context")
                .containsIgnoringCase("only");
        // User prompt carries the compressed context and the question.
        assertThat(userPrompt.getValue())
                .contains("What is the refund policy?")
                .contains("The refund policy allows full refunds within 30 days.");
        assertThat(answer).isEqualTo(userPrompt.getValue());
    }

    @Test
    void promptNeverContainsTheApiKey() {
        LlmClient llmClient = mock(LlmClient.class);
        when(llmClient.complete(anyString(), anyString())).thenReturn("ok");

        LlmService service = new LlmService(llmClient);
        service.answer("question", "context");

        ArgumentCaptor<String> systemPrompt = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(llmClient).complete(systemPrompt.capture(), userPrompt.capture());

        String prompts = systemPrompt.getValue() + userPrompt.getValue();
        assertThat(prompts).doesNotContain("sk-", "api_key", "api-key", "Bearer");
    }

    @Test
    void blankQuestionIsRejected() {
        LlmService service = new LlmService(mock(LlmClient.class));

        assertThatThrownBy(() -> service.answer("   ", "context"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void nullContextIsTreatedAsEmpty() {
        LlmClient llmClient = mock(LlmClient.class);
        when(llmClient.complete(anyString(), anyString())).thenReturn("I don't know.");

        LlmService service = new LlmService(llmClient);
        assertThat(service.answer("question", null)).isEqualTo("I don't know.");

        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(llmClient).complete(anyString(), userPrompt.capture());
        assertThat(userPrompt.getValue()).contains("Context:\n").contains("Question:\nquestion");
    }
}
