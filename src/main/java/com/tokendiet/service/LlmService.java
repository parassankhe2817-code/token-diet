package com.tokendiet.service;

import com.tokendiet.exception.ApiException;
import com.tokendiet.llm.LlmClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Isolated LLM integration layer: builds the prompt that grounds the model
 * in the supplied (compressed) context and delegates the HTTP call to the
 * configured {@link LlmClient}.
 *
 * <p>The API key is handled exclusively by the {@link LlmClient}
 * implementation; it never appears in prompts, responses, or DTOs.
 */
@Service
public class LlmService {

    /**
     * Instructs the model to answer strictly from the provided context and
     * to admit when the context does not contain the answer.
     */
    private static final String SYSTEM_PROMPT = """
            You are a precise, helpful assistant for Token-Diet.
            Answer the user's question using ONLY the supplied context below.
            If the context does not contain the information needed to answer,
            say that you do not know. Do not invent, guess, or use outside
            knowledge. Be concise.
            """;

    private final LlmClient llmClient;

    public LlmService(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    /**
     * Asks the LLM to answer {@code question} using only
     * {@code compressedContext} as evidence.
     *
     * @return the model's answer text
     */
    public String answer(String question, String compressedContext) {
        if (question == null || question.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Question must not be blank");
        }
        String context = compressedContext == null ? "" : compressedContext;
        String userPrompt = "Context:\n" + context + "\n\nQuestion:\n" + question;
        return llmClient.complete(SYSTEM_PROMPT, userPrompt);
    }
}
