package com.example.rag.config;

import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TextSplitterConfig {

    /**
     * Token-based TextSplitter dành cho tài liệu Loại A (Quy trình hoàn tiền).
     * Loại A có cấu trúc danh sách các bước chặt chẽ.
     * Cấu hình minChunkSizeChars được đặt đủ lớn để đảm bảo một bước ngắn (nếu bị cắt)
     * sẽ không đứng trơ trọi thành một chunk riêng, mà sẽ được gộp vào chunk kề trước,
     * qua đó bảo vệ mạch ngữ cảnh của quy trình.
     */
    @Bean
    public TextSplitter typeATokenTextSplitter() {
        int defaultChunkSize = 800; // Số token tối đa mỗi chunk
        int minChunkSizeChars = 350; // Ký tự tối thiểu để bảo vệ ngữ cảnh (Context preservation)
        int minChunkLengthToEmbed = 5; 
        int maxNumChunks = 10000;
        boolean keepSeparator = true;

        return new TokenTextSplitter(
                defaultChunkSize, 
                minChunkSizeChars, 
                minChunkLengthToEmbed, 
                maxNumChunks, 
                keepSeparator
        );
    }

    /**
     * Header-based TextSplitter dành cho tài liệu Loại B (Quy chế khách hàng thân thiết).
     * Loại B có cấu trúc bài viết dài, phân chia theo đề mục markdown.
     * Sử dụng HeaderBasedTextSplitter (custom implementation hoặc thư viện tương đương)
     * để chia tài liệu theo cấu trúc heading (ví dụ: # Chương I, ## Điều 1...).
     */
    @Bean
    public TextSplitter typeBHeaderBasedTextSplitter() {
        return new HeaderBasedTextSplitter();
    }
}
