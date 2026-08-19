package com.tokendiet.evaluation;

import com.tokendiet.compression.Tokens;

import java.util.HashSet;
import java.util.Set;

/**
 * Experimental heuristic for comparing two LLM answers.
 *
 * <p>Similarity is the Jaccard overlap of content tokens between the two
 * answers, expressed as a percentage (0-100). It is a cheap, deterministic
 * lexical proxy — NOT a semantic or human-grade evaluation. Identical text
 * scores 100; completely disjoint text scores 0.
 */
public final class AnswerSimilarity {

    private AnswerSimilarity() {
    }

    /**
     * @return content-token Jaccard similarity of {@code a} and {@code b},
     *         as a percentage (0.0-100.0). Both blank/empty -> 100.0;
     *         exactly one blank -> 0.0.
     */
    public static double similarity(String a, String b) {
        Set<String> tokensA = new HashSet<>(Tokens.tokenize(a));
        Set<String> tokensB = new HashSet<>(Tokens.tokenize(b));

        if (tokensA.isEmpty() && tokensB.isEmpty()) {
            return 100.0;
        }
        if (tokensA.isEmpty() || tokensB.isEmpty()) {
            return 0.0;
        }

        Set<String> intersection = new HashSet<>(tokensA);
        intersection.retainAll(tokensB);

        Set<String> union = new HashSet<>(tokensA);
        union.addAll(tokensB);

        return Math.round(100.0 * intersection.size() / union.size() * 10.0) / 10.0;
    }
}