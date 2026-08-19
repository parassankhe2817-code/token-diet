package com.tokendiet.compression;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects obvious redundancy: a candidate sentence is redundant if its
 * content-token set overlaps heavily (Jaccard similarity &ge; threshold)
 * with an already-kept sentence.
 */
@Component
public class RedundancyDetector {

    /**
     * @param candidate  sentence to check
     * @param kept       sentences already selected, in order
     * @param threshold  Jaccard similarity at or above which the candidate
     *                   is considered redundant
     */
    public boolean isRedundant(String candidate, List<String> kept, double threshold) {
        Set<String> candidateTokens = new HashSet<>(Tokens.tokenize(candidate));
        if (candidateTokens.isEmpty()) {
            return false;
        }
        for (String keptSentence : kept) {
            Set<String> keptTokens = new HashSet<>(Tokens.tokenize(keptSentence));
            if (jaccard(candidateTokens, keptTokens) >= threshold) {
                return true;
            }
        }
        return false;
    }

    private static double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) {
            return 1.0;
        }
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        if (union.isEmpty()) {
            return 0.0;
        }
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        return (double) intersection.size() / union.size();
    }
}
