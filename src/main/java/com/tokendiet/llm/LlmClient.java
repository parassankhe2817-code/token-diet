package com.tokendiet.llm;

/**
 * Abstraction over the external LLM API so the rest of the application is
 * decoupled from any specific provider (OpenAI, OpenRouter, Ollama, ...).
 *
 * <p>The API key lives only inside implementations and is never exposed
 * through this interface, the controllers, or the frontend.
 */
public interface LlmClient {

    /**
     * Sends a chat completion request and returns the assistant's answer.
     *
     * @param systemPrompt instructions the model should follow
     * @param userPrompt   the user turn (typically context + question)
     * @return the model's answer text
     */
    String complete(String systemPrompt, String userPrompt);
}
