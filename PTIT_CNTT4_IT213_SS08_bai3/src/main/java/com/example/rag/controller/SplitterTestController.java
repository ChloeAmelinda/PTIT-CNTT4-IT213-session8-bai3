package com.example.rag.controller;

import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.ai.document.Document;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/splitter")
public class SplitterTestController {

    private final TextSplitter typeASplitter;
    private final TextSplitter typeBSplitter;

    @Autowired
    public SplitterTestController(
            @Qualifier("typeATokenTextSplitter") TextSplitter typeASplitter,
            @Qualifier("typeBHeaderBasedTextSplitter") TextSplitter typeBSplitter) {
        this.typeASplitter = typeASplitter;
        this.typeBSplitter = typeBSplitter;
    }

    @PostMapping("/test-type-a")
    public List<Document> testTypeA(@RequestBody Map<String, String> request) {
        String text = request.getOrDefault("content", "");
        return typeASplitter.apply(List.of(new Document(text)));
    }

    @PostMapping("/test-type-b")
    public List<Document> testTypeB(@RequestBody Map<String, String> request) {
        String text = request.getOrDefault("content", "");
        return typeBSplitter.apply(List.of(new Document(text)));
    }
}
