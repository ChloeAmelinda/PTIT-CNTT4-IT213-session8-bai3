package com.example.rag.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service xử lý truy vấn phòng thủ, đảm bảo tìm kiếm an toàn và không gọi LLM nếu không có thông tin tương thích.
 */
@Service
public class RAGRetrievalService {

    private static final Logger log = LoggerFactory.getLogger(RAGRetrievalService.class);

    private final VectorStore vectorStore;

    @Value("${rag.retrieval.similarity-threshold:0.75}")
    private double similarityThreshold;

    @Value("${rag.retrieval.top-k:3}")
    private int topK;

    public RAGRetrievalService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Tìm kiếm tài liệu tương đồng an toàn:
     * - Cắt giới hạn theo ngưỡng Similarity (similarityThreshold).
     * - Giới hạn số lượng tài liệu trả về (topK).
     */
    public List<Document> retrieveSecurely(String query) {
        log.info("Performing defensive retrieval for query: '{}', threshold: {}, topK: {}", query, similarityThreshold, topK);
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(similarityThreshold)
                .build();

        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        log.info("Found {} documents above the similarity threshold.", documents.size());

        return documents;
    }
}
