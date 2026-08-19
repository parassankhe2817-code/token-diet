package com.tokendiet.service;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.knuddels.jtokkit.api.EncodingRegistry;
import com.knuddels.jtokkit.api.EncodingType;
import com.knuddels.jtokkit.api.ModelType;
import com.tokendiet.config.AppProperties;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Accurate token counting using the BPE tokenizer of the LLM model the
 * application is configured for (jtokkit = Java port of OpenAI's tiktoken).
 *
 * <p>This is deliberately <em>not</em> an estimate: counts come from the real
 * tokenizer (byte-pair encoding with the model's vocabulary), so character,
 * word, or whitespace heuristics are never used.
 *
 * <p>The model is selected via {@code app.tokens.model}. Known OpenAI model
 * names are mapped to their tokenizer; unknown or future model names fall
 * back to {@code o200k_base}, the encoding used by current OpenAI chat
 * models, so counting keeps working without code changes.
 */
@Service
public class TokenCounterService {

    /** Encoding used when the configured model is unknown or not yet supported. */
    static final EncodingType FALLBACK_ENCODING = EncodingType.O200K_BASE;

    private final Encoding encoding;
    private final String model;

    public TokenCounterService(AppProperties appProperties) {
        this.model = appProperties.getTokens().getModel();
        this.encoding = resolveEncoding(model);
    }

    /**
     * Counts the number of tokens in {@code text} using the configured
     * model's tokenizer.
     *
     * @param text the text to count; {@code null} or blank counts as 0
     * @return the token count (never negative)
     */
    public int countTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return encoding.countTokens(text);
    }

    /** The model whose tokenizer is in use. */
    public String getModel() {
        return model;
    }

    /** The tokenizer (encoding) name in use, e.g. {@code o200k_base}. */
    public String getEncodingName() {
        return encoding.getName();
    }

    private static Encoding resolveEncoding(String model) {
        EncodingRegistry registry = Encodings.newDefaultEncodingRegistry();
        ModelType modelType = resolveModelType(model);
        return modelType != null
                ? registry.getEncodingForModel(modelType)
                : registry.getEncoding(FALLBACK_ENCODING);
    }

    /**
     * Maps a model name like {@code gpt-4o} or {@code gpt-3.5-turbo} to the
     * corresponding {@link ModelType}; returns {@code null} when unknown.
     */
    private static ModelType resolveModelType(String model) {
        if (model == null || model.isBlank()) {
            return null;
        }
        String normalized = model.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .toUpperCase(Locale.ROOT);
        try {
            return ModelType.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
