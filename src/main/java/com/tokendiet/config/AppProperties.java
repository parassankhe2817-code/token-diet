package com.tokendiet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Application configuration bound from {@code application.properties}.
 *
 * <p>Secret values (API keys) are never hard-coded: they are injected from
 * environment variables via placeholders in {@code application.properties},
 * e.g. {@code app.api-key=${TOKEN_DIET_API_KEY:}}.
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /** Generic API key for future integrations (LLM providers, etc.). */
    private String apiKey = "";

    private final Chunking chunking = new Chunking();
    private final Compression compression = new Compression();
    private final Tokens tokens = new Tokens();
    private final Llm llm = new Llm();

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public Chunking getChunking() {
        return chunking;
    }

    public Compression getCompression() {
        return compression;
    }

    public Tokens getTokens() {
        return tokens;
    }

    public Llm getLlm() {
        return llm;
    }

    /** Document chunking settings ({@code app.chunking.*}). */
    public static class Chunking {

        /** Target maximum size of a text chunk, in characters. */
        private int maxChunkSize = 1000;

        public int getMaxChunkSize() {
            return maxChunkSize;
        }

        public void setMaxChunkSize(int maxChunkSize) {
            this.maxChunkSize = maxChunkSize;
        }
    }

    /** Token counting settings ({@code app.tokens.*}). */
    public static class Tokens {

        /**
         * LLM model whose tokenizer is used for accurate token counting.
         * Known OpenAI model names map to their real BPE tokenizer; unknown
         * names fall back to o200k_base (current OpenAI chat encodings).
         */
        private String model = "gpt-4o";

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }

    /** LLM integration settings ({@code app.llm.*}). */
    public static class Llm {

        /**
         * LLM provider name. Selects the default base URL when
         * {@link #baseUrl} is not set explicitly (openai, ollama, openrouter).
         */
        private String provider = "openai";

        /** Chat model to use, e.g. gpt-4o-mini. */
        private String model = "gpt-4o-mini";

        /**
         * Base URL of the OpenAI-compatible API. When blank, a default is
         * derived from {@link #provider}.
         */
        private String baseUrl = "";

        /**
         * API key injected from the environment (LLM_API_KEY, falling back to
         * TOKEN_DIET_API_KEY). Never hard-coded, never returned by the API.
         */
        private String apiKey = "";

        /** Connect/read timeout for LLM requests, in seconds. */
        private int timeoutSeconds = 60;

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }
    }

    /** Sentence-level context compression settings ({@code app.compression.*}). */
    public static class Compression {

        /**
         * Minimum relevance score a sentence needs to be kept. Scores are
         * BM25-based; sentences sharing no content words with the query score 0,
         * so any positive threshold drops completely unrelated sentences.
         */
        private double minRelevance = 0.1;

        /**
         * Token-set Jaccard overlap at or above which a sentence is considered
         * redundant with an already-kept sentence.
         */
        private double redundancyThreshold = 0.75;

        public double getMinRelevance() {
            return minRelevance;
        }

        public void setMinRelevance(double minRelevance) {
            this.minRelevance = minRelevance;
        }

        public double getRedundancyThreshold() {
            return redundancyThreshold;
        }

        public void setRedundancyThreshold(double redundancyThreshold) {
            this.redundancyThreshold = redundancyThreshold;
        }
    }
}
