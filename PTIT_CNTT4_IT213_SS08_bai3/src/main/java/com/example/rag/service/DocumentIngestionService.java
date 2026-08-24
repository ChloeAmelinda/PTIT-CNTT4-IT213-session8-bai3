package com.example.rag.service;

import com.example.rag.dto.IngestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DocumentIngestionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;
    private final Resource resource;

    // Yêu cầu: Sử dụng Constructor Injection
    public DocumentIngestionService(
            VectorStore vectorStore,
            @Value("classpath:documents/company_policy.md") Resource resource) {
        this.vectorStore = vectorStore;
        this.resource = resource;
    }

    // Yêu cầu: Bổ sung annotation @Transactional để đảm bảo tính nhất quán
    @Transactional
    public IngestResponse ingestDocument() {
        try {
            // Yêu cầu: Xử lý ngoại lệ khi file tài liệu không tồn tại
            if (resource == null || !resource.exists()) {
                log.error("Document file does not exist or was not provided.");
                throw new IllegalArgumentException("Document file does not exist: " + (resource != null ? resource.getFilename() : "null"));
            }

            log.info("Started reading Markdown document from file: {}", resource.getFilename());

            // Yêu cầu: Bổ sung metadata động (category, source_file)
            MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                    .withAdditionalMetadata("category", "CSKH")
                    .withAdditionalMetadata("source_file", resource.getFilename())
                    .build();

            // Yêu cầu: Đọc tài liệu từ Resource sử dụng MarkdownDocumentReader
            MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
            List<Document> documents = reader.get();
            log.info("Successfully parsed {} raw document(s).", documents.size());

            // Yêu cầu: Sử dụng TokenTextSplitter (chunkSize = 600, minChunkSizeChars = 120, maxTokens = 10000)
            TokenTextSplitter splitter = new TokenTextSplitter(
                    600,     // chunkSize
                    120,     // minChunkSizeChars
                    5,       // minChunkLengthToEmbed
                    10000,   // maxTokens (maxNumChunks)
                    true     // keepSeparator
            );

            List<Document> splitDocuments = splitter.apply(documents);
            log.info("Split into {} chunk(s). Preparing to ingest into VectorStore...", splitDocuments.size());

            // Yêu cầu: Nạp vào VectorStore
            vectorStore.add(splitDocuments);

            log.info("Successfully ingested document into VectorStore!");

            return new IngestResponse(
                    resource.getFilename(),
                    splitDocuments.size(),
                    "Successfully partitioned and stored " + splitDocuments.size() + " chunks into PGVector Store (Supabase)."
            );

        } catch (Exception e) {
            // Yêu cầu: Xử lý ngoại lệ bằng try-catch và logging SLF4J
            log.error("An error occurred during document ingestion: {}", e.getMessage(), e);
            throw new RuntimeException("Document ingestion error: " + e.getMessage(), e);
        }
    }
}
