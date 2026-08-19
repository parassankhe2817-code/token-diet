package com.tokendiet.service;

import com.tokendiet.compression.CompressionLevel;
import com.tokendiet.compression.RedundancyDetector;
import com.tokendiet.compression.SentenceScorer;
import com.tokendiet.compression.SentenceSplitter;
import com.tokendiet.config.AppProperties;
import com.tokendiet.model.CompressionResult;
import com.tokendiet.model.SentenceEvaluation;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Sentence-level context compressor.
 *
 * <p>For every sentence the service: computes a relevance score against the
 * user query (via the pluggable {@link SentenceScorer}), drops sentences
 * below the minimum relevance, and drops sentences that are obviously
 * redundant with already-selected ones (via {@link RedundancyDetector}).
 * Kept sentences are unchanged and stay in their original order, so the
 * original meaning is preserved as much as possible.
 *
 * <p>No LLM call is made here.
 */
@Service
public class TokenCompressionService {

    private final SentenceSplitter sentenceSplitter;
    private final SentenceScorer sentenceScorer;
    private final RedundancyDetector redundancyDetector;
    private final TokenCounterService tokenCounter;
    private final AppProperties appProperties;

    public TokenCompressionService(SentenceSplitter sentenceSplitter,
                                   SentenceScorer sentenceScorer,
                                   RedundancyDetector redundancyDetector,
                                   TokenCounterService tokenCounter,
                                   AppProperties appProperties) {
        this.sentenceSplitter = sentenceSplitter;
        this.sentenceScorer = sentenceScorer;
        this.redundancyDetector = redundancyDetector;
        this.tokenCounter = tokenCounter;
        this.appProperties = appProperties;
    }

    /**
     * Compresses the retrieved {@code chunks} down to the sentences most
     * relevant to {@code query}, using the balanced (default) level.
     */
    public CompressionResult compress(String query, List<String> chunks) {
        return compress(query, chunks, CompressionLevel.BALANCED);
    }

    /**
     * Compresses the retrieved {@code chunks} down to the sentences most
     * relevant to {@code query}. The {@code level} tunes how much context is
     * retained by adjusting the relevance and redundancy thresholds — never
     * by targeting an arbitrary token count.
     */
    public CompressionResult compress(String query, List<String> chunks, CompressionLevel level) {
        CompressionLevel effectiveLevel = level == null ? CompressionLevel.BALANCED : level;
        String originalContext = chunks == null ? "" : String.join("\n\n", chunks);
        List<String> sentences = sentenceSplitter.split(originalContext);
        int originalTokenCount = tokenCounter.countTokens(originalContext);

        if (sentences.isEmpty()) {
            return new CompressionResult(
                    originalContext, "", originalTokenCount, 0,
                    originalTokenCount, originalTokenCount == 0 ? 0.0 : 100.0,
                    List.of(), List.of(), List.of());
        }

        double baseMinRelevance = appProperties.getCompression().getMinRelevance();
        double baseRedundancyThreshold = appProperties.getCompression().getRedundancyThreshold();
        double minRelevance = effectiveLevel.effectiveMinRelevance(baseMinRelevance);
        double redundancyThreshold = effectiveLevel.effectiveRedundancyThreshold(baseRedundancyThreshold);

        double[] scores = new double[sentences.size()];
        for (int i = 0; i < sentences.size(); i++) {
            scores[i] = sentenceScorer.score(query, sentences.get(i), sentences);
        }

        boolean[] keep = new boolean[sentences.size()];
        String[] reasons = new String[sentences.size()];
        List<String> kept = new ArrayList<>();

        for (int i = 0; i < sentences.size(); i++) {
            if (scores[i] < minRelevance) {
                reasons[i] = "low_relevance";
                continue;
            }
            if (redundancyDetector.isRedundant(sentences.get(i), kept, redundancyThreshold)) {
                reasons[i] = "redundant";
                continue;
            }
            keep[i] = true;
            reasons[i] = "kept";
            kept.add(sentences.get(i));
        }

        // Safety net: never return an empty context when sentences existed —
        // keep the single most relevant sentence to preserve some meaning.
        if (kept.isEmpty()) {
            int best = 0;
            for (int i = 1; i < sentences.size(); i++) {
                if (scores[i] > scores[best]) {
                    best = i;
                }
            }
            keep[best] = true;
            reasons[best] = "fallback";
            kept.add(sentences.get(best));
        }

        // Level cap: if more sentences survived than the level wants, keep the
        // highest-scoring ones and trim the least relevant survivors. This is a
        // ceiling (never a target), so the most relevant context always wins.
        int maxSentences = effectiveLevel.getMaxSentences();
        if (kept.size() > maxSentences) {
            List<Integer> selected = IntStream.range(0, sentences.size())
                    .filter(i -> keep[i])
                    .boxed()
                    .sorted(Comparator.comparingDouble((Integer i) -> scores[i]).reversed()
                            .thenComparingInt(i -> i))
                    .limit(maxSentences)
                    .collect(Collectors.toList());
            for (int i = 0; i < sentences.size(); i++) {
                if (keep[i] && !selected.contains(i)) {
                    keep[i] = false;
                    reasons[i] = "capped";
                }
            }
            kept.clear();
            for (int i = 0; i < sentences.size(); i++) {
                if (keep[i]) {
                    kept.add(sentences.get(i));
                }
            }
        }

        List<SentenceEvaluation> sentenceEvaluations = new ArrayList<>();
        for (int i = 0; i < sentences.size(); i++) {
            sentenceEvaluations.add(new SentenceEvaluation(
                    sentences.get(i),
                    scores[i],
                    keep[i],
                    reasons[i] != null ? reasons[i] : (keep[i] ? "kept" : "low_relevance")
            ));
        }

        String compressedContext = String.join(" ", kept);
        List<String> removedSentences = IntStream.range(0, sentences.size())
                .filter(i -> !keep[i])
                .mapToObj(sentences::get)
                .toList();

        int compressedTokenCount = tokenCounter.countTokens(compressedContext);
        int tokensSaved = originalTokenCount - compressedTokenCount;
        double compressionPercentage = originalTokenCount == 0 ? 0.0
                : Math.round(100.0 * tokensSaved / originalTokenCount * 10.0) / 10.0;

        return new CompressionResult(
                originalContext,
                compressedContext,
                originalTokenCount,
                compressedTokenCount,
                tokensSaved,
                compressionPercentage,
                removedSentences,
                List.copyOf(kept),
                List.copyOf(sentenceEvaluations));
    }
}
