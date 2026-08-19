package com.tokendiet.compression;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Shared tokenization for the compression pipeline: lowercase alphanumeric
 * tokens with common English stopwords removed, so relevance scoring and
 * redundancy detection operate on content words.
 */
public final class Tokens {

    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "been", "being", "but", "by", "for",
            "from", "had", "has", "have", "he", "her", "his", "i", "if", "in", "is", "it",
            "its", "of", "on", "or", "our", "she", "so", "than", "that", "the", "their",
            "them", "then", "there", "these", "they", "this", "to", "was", "we", "were",
            "what", "when", "where", "which", "who", "will", "with", "you", "your",
            "above", "after", "before", "below", "off", "over", "under", "upon", "within"
    );

    private Tokens() {
    }

    public static List<String> tokenize(String text) {
        if (text == null) {
            return List.of();
        }
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
                .filter(t -> !t.isEmpty())
                .filter(t -> !STOPWORDS.contains(t))
                .toList();
    }
}
