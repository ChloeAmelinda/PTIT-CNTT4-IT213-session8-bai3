package com.example.rag.config;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import java.util.List;
import java.util.Collections;

/**
 * Lớp giả lập cho Header-based Text Splitter.
 * Trong thực tế, có thể sử dụng thư viện như commonmark để parse các Node
 * và cắt văn bản dựa trên cấp độ của Header (H1, H2, H3...).
 */
public class HeaderBasedTextSplitter extends TextSplitter {

    @Override
    protected List<String> splitText(String text) {
        // Implementation thực tế sẽ parse markdown text và split theo `#`
        // Ở đây trả về list rỗng hoặc bản thân text để demo việc tạo bean
        return text != null ? List.of(text) : Collections.emptyList();
    }
}
