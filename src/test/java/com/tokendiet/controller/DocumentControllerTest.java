package com.tokendiet.controller;

import com.jayway.jsonpath.JsonPath;
import com.tokendiet.repository.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DocumentRepository documentRepository;

    @Test
    void uploadTextDocumentStoresDocumentAndChunks() throws Exception {
        String content = "This is a sample document.\n\n"
                + "Another paragraph with more words. ".repeat(50);

        MvcResult result = mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile(
                                "file", "sample.txt", "text/plain", content.getBytes())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentId").isNotEmpty())
                .andExpect(jsonPath("$.filename").value("sample.txt"))
                .andExpect(jsonPath("$.contentType").value("text/plain"))
                .andExpect(jsonPath("$.charCount").value(content.length()))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        String documentId = JsonPath.read(body, "$.documentId");
        int chunkCount = JsonPath.read(body, "$.chunkCount");

        assertThat(chunkCount).isGreaterThan(1);
        assertThat(documentRepository.findById(documentId)).isPresent();
        assertThat(documentRepository.findChunksByDocumentId(documentId)).hasSize(chunkCount);
    }

    @Test
    void uploadPdfIsRejected() throws Exception {
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile(
                                "file", "doc.pdf", "application/pdf", "%PDF-1.4 fake".getBytes())))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void uploadEmptyFileIsRejected() throws Exception {
        mockMvc.perform(multipart("/api/documents/upload")
                        .file(new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0])))
                .andExpect(status().isBadRequest());
    }
}
