package com.tokendiet.compression;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Default {@link SentenceScorer}: BM25 relevance over the candidate sentence
 * corpus, with IDF computed from the sentences themselves. Stopword-filtered
 * tokens only, so sentences sharing no content words with the query score 0.
 */
@Component
public class Bm25SentenceScorer implements SentenceScorer {

    private static final double K1 = 1.5;
    private static final double B = 0.75;

    @Override
    public double score(String query, String sentence, List<String> corpus) {
        List<String> queryTerms = Tokens.tokenize(query);
        List<String> sentenceTerms = Tokens.tokenize(sentence);
        if (queryTerms.isEmpty() || sentenceTerms.isEmpty()) {
            return 0;
        }

        int docCount = corpus.size();
        double avgDocLength = corpus.stream()
                .mapToInt(doc -> Tokens.tokenize(doc).size())
                .average()
                .orElse(1.0);

        Map<String, Integer> documentFrequency = new HashMap<>();
        for (String doc : corpus) {
            new HashSet<>(Tokens.tokenize(doc))
                    .forEach(term -> documentFrequency.merge(term, 1, Integer::sum));
        }

        Map<String, Integer> termFrequency = new HashMap<>();
        sentenceTerms.forEach(term -> termFrequency.merge(term, 1, Integer::sum));

        int docLength = sentenceTerms.size();
        double score = 0;
        for (String term : new HashSet<>(queryTerms)) {
            int tf = termFrequency.getOrDefault(term, 0);
            if (tf == 0) {
                continue;
            }
            int df = documentFrequency.getOrDefault(term, 0);
            double idf = Math.log(1 + (docCount - df + 0.5) / (df + 0.5));
            double normalizedTf = tf * (K1 + 1) / (tf + K1 * (1 - B + B * docLength / avgDocLength));
            score += idf * normalizedTf;
        }
        return score;
    }
}
