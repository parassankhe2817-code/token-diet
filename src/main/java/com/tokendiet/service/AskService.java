package com.tokendiet.service;

import com.tokendiet.compression.CompressionLevel;
import com.tokendiet.evaluation.AnswerSimilarity;
import com.tokendiet.exception.ApiException;
import com.tokendiet.model.CompressionResult;
import com.tokendiet.model.dto.AskResponse;
import com.tokendiet.model.dto.ComparisonResult;
import com.tokendiet.model.dto.EvaluationResult;
import com.tokendiet.model.dto.SearchRequest;
import com.tokendiet.model.dto.SearchResponse;
import com.tokendiet.model.dto.SearchResult;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Orchestrates the full RAG pipeline behind POST /api/ask:
 *
 * <pre>
 *   Question
 *     -&gt; Vector Search
 *     -&gt; Retrieve Chunks
 *     -&gt; Token-Diet Compression
 *     -&gt; Count Tokens
 *     -&gt; LLM API
 *     -&gt; Answer
 * </pre>
 *
 * <p>Every latency is measured in milliseconds with {@link System#nanoTime()}
 * around the real pipeline step — nothing is simulated or estimated.
 *
 * <p>With {@code compare=true} the pipeline additionally runs the question
 * against the <em>uncompressed</em> retrieved context and reports an A/B
 * {@link ComparisonResult} (same retrieval, with vs. without compression).
 */
@Service
public class AskService {

    private static final int ASK_TOP_K = 5;

    private final RetrievalService retrievalService;
    private final TokenCompressionService compressionService;
    private final LlmService llmService;

    public AskService(RetrievalService retrievalService,
                      TokenCompressionService compressionService,
                      LlmService llmService) {
        this.retrievalService = retrievalService;
        this.compressionService = compressionService;
        this.llmService = llmService;
    }

    public AskResponse ask(String question, boolean compare) {
        return ask(question, compare, false, CompressionLevel.BALANCED);
    }

    public AskResponse ask(String question, boolean compare, CompressionLevel level) {
        return ask(question, compare, false, level);
    }

    public AskResponse ask(String question, boolean compare, boolean evaluate, CompressionLevel level) {
        CompressionLevel effectiveLevel = level == null ? CompressionLevel.BALANCED : level;
        long startNanos = System.nanoTime();
        if (question == null || question.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Question must not be blank");
        }

        // 1-2. Vector search -> retrieve top chunks (retrieval latency).
        long retrievalStart = System.nanoTime();
        SearchResponse search = retrievalService.search(new SearchRequest(question, ASK_TOP_K));
        long retrievalLatencyMs = millisSince(retrievalStart);
        List<String> chunkTexts = search.results().stream()
                .map(SearchResult::text)
                .toList();

        // 3-4. Token-Diet compression, including token counting (compression latency).
        long compressionStart = System.nanoTime();
        CompressionResult compression = compressionService.compress(question, chunkTexts, effectiveLevel);
        long compressionLatencyMs = millisSince(compressionStart);

        // 5-6. LLM API on the compressed context (LLM latency).
        long llmStart = System.nanoTime();
        String answer = llmService.answer(question, compression.compressedContext());
        long llmLatencyMs = millisSince(llmStart);

        long totalLatencyMs = millisSince(startNanos);

        // Evaluation mode (and/or A/B compare): additionally run the same question
        // against the full uncompressed context and capture that answer.
        ComparisonResult comparison = null;
        EvaluationResult evaluation = null;
        if (compare || evaluate) {
            UncompressedRun run = runWithoutCompression(question, chunkTexts);
            long latencyWithCompression = retrievalLatencyMs + compressionLatencyMs + llmLatencyMs;
            long latencyWithoutCompression = retrievalLatencyMs + run.latencyMs();
            long latencyDifference = latencyWithCompression - latencyWithoutCompression;

            if (compare) {
                comparison = new ComparisonResult(
                        compression.originalTokenCount(),
                        compression.compressedTokenCount(),
                        compression.tokensSaved(),
                        compression.compressionPercentage(),
                        latencyWithoutCompression,
                        latencyWithCompression,
                        latencyDifference);
            }
            if (evaluate) {
                evaluation = new EvaluationResult(
                        run.answer(),
                        answer,
                        compression.originalTokenCount(),
                        compression.compressedTokenCount(),
                        compression.tokensSaved(),
                        compression.compressionPercentage(),
                        latencyWithoutCompression,
                        latencyWithCompression,
                        latencyDifference,
                        AnswerSimilarity.similarity(run.answer(), answer));
            }
        }

        return new AskResponse(
                answer,
                compression.originalTokenCount(),
                compression.compressedTokenCount(),
                compression.tokensSaved(),
                compression.compressionPercentage(),
                totalLatencyMs,
                retrievalLatencyMs,
                compressionLatencyMs,
                llmLatencyMs,
                comparison,
                evaluation,
                compression.originalContext(),
                compression.compressedContext(),
                search.results(),
                compression.sentenceEvaluations());
    }

    /**
     * Runs the same question against the full (uncompressed) retrieved context
     * and captures both the answer and its LLM latency. The retrieval step is
     * shared, so any latency comparison includes the identical retrieval latency.
     */
    private UncompressedRun runWithoutCompression(String question, List<String> chunkTexts) {
        String fullContext = String.join("\n\n", chunkTexts);
        long llmStart = System.nanoTime();
        String uncompressedAnswer = llmService.answer(question, fullContext);
        return new UncompressedRun(uncompressedAnswer, millisSince(llmStart));
    }

    private record UncompressedRun(String answer, long latencyMs) {
    }

    private static long millisSince(long startNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
    }
}
