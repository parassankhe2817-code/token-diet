package com.tokendiet.compression;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Splits text into sentences on {@code .!?} followed by whitespace and an
 * uppercase letter, number or quote. Common abbreviations (Dr., Mr., etc.)
 * are kept attached to the following text so they do not create false
 * sentence boundaries.
 */
@Component
public class SentenceSplitter {

    /**
     * Common English abbreviations that end in a period but do not terminate
     * a sentence (titles, honorifics, Latin abbreviations, etc.).
     */
    private static final Set<String> ABBREVIATIONS = Set.of(
            "dr", "mr", "mrs", "ms", "prof", "sr", "jr", "st", "vs", "etc",
            "inc", "ltd", "co", "dept", "est", "fig", "no", "vol", "al",
            "gen", "capt", "gov", "sen", "rev", "hon"
    );

    private static final Pattern BOUNDARY =
            Pattern.compile("(?<=[.!?])\\s+(?=[A-Z0-9\"'(\\[])");

    public List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        List<String> sentences = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String piece : BOUNDARY.split(text.trim())) {
            String trimmed = piece.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (endsSentence(trimmed) && !isLikelyAbbreviation(trimmed)) {
                append(current, trimmed);
                sentences.add(current.toString());
                current.setLength(0);
            } else {
                append(current, trimmed);
            }
        }
        if (current.length() > 0) {
            sentences.add(current.toString());
        }
        return sentences;
    }

    private static boolean endsSentence(String piece) {
        return piece.endsWith(".") || piece.endsWith("!") || piece.endsWith("?");
    }

    private static boolean isLikelyAbbreviation(String piece) {
        if (!piece.endsWith(".")) {
            return false;
        }
        // Only the word directly before the period matters: "Dr." and
        // "Smith and Mr." both end in an abbreviation, while "One." or
        // "arrived." do not.
        String beforePeriod = piece.substring(0, piece.length() - 1);
        int lastSpace = beforePeriod.lastIndexOf(' ');
        String lastWord = lastSpace >= 0 ? beforePeriod.substring(lastSpace + 1) : beforePeriod;
        if (lastWord.isEmpty()) {
            return false;
        }
        // Single-letter initials ("J. Smith") never terminate a sentence.
        if (lastWord.length() == 1 && Character.isLetter(lastWord.charAt(0))) {
            return true;
        }
        return ABBREVIATIONS.contains(lastWord.toLowerCase(Locale.ROOT));
    }

    private static void append(StringBuilder sb, String piece) {
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(piece);
    }
}
