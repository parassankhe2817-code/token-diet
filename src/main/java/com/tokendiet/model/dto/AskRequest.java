package com.tokendiet.model.dto;

/**
 * Request body for POST /api/ask.
 *
 * @param question         the user's question
 * @param compare          when {@code true}, also runs the question without
 *                         compression and returns a {@link ComparisonResult}
 *                         (defaults to {@code false})
 * @param evaluate         when {@code true}, also runs the question without
 *                         compression and returns an {@link EvaluationResult}
 *                         with both answers and experimental quality metrics
 *                         (defaults to {@code false})
 * @param compressionLevel one of {@code "low"}, {@code "balanced"} or
 *                         {@code "aggressive"}; blank/null defaults to
 *                         {@code "balanced"}
 */
public record AskRequest(String question, Boolean compare, Boolean evaluate, String compressionLevel) {

    public AskRequest(String question, Boolean compare) {
        this(question, compare, null, null);
    }
}
