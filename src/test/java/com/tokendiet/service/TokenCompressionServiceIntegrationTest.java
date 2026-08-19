package com.tokendiet.service;

import com.tokendiet.model.CompressionResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TokenCompressionServiceIntegrationTest {

    @Autowired
    private TokenCompressionService service;

    @Test
    void compressesWithDefaultConfiguration() {
        CompressionResult result = service.compress("refund policy", List.of(
                "Our refund policy allows full refunds within thirty days of purchase. "
                        + "The shipping team packs items carefully. "
                        + "Refund processing is quick and easy."));

        assertThat(result.keptSentences()).hasSize(2);
        assertThat(result.removedSentences()).hasSize(1);
        assertThat(result.compressionPercentage()).isGreaterThan(0);
    }
}
