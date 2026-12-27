package com.example.llm_basics.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rag")
public class RAGController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final RetrievalAugmentationAdvisor retrievalAugmentationAdvisor;

    @Value("classpath:/promptTemplates/systemPromptRandomDataTemplate.st")
    Resource systemPromptRandomDataTemplate;

    @Value("classpath:/promptTemplates/systemPromptDocumentDataTemplate.st")
    Resource systemPromptDocumentDataTemplate;

    public RAGController(ChatClient.Builder builder, VectorStore vectorStore,
                         RetrievalAugmentationAdvisor retrievalAugmentationAdvisor) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
        this.retrievalAugmentationAdvisor = retrievalAugmentationAdvisor;
    }

    @GetMapping("/random-chat")
    public ResponseEntity<String> randomChat(@RequestParam("message") String message) {

        SearchRequest searchRequest = SearchRequest.builder()
                .query(message)
                .topK(3)
                .similarityThreshold(0.5)
                .build();

        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);

        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));

        String answer = chatClient.prompt()
                .system(promptSystemSpec ->
                        promptSystemSpec.text(systemPromptRandomDataTemplate)
                                .param("documents", similarContext))
                .user(message)
                .call().content();

        return ResponseEntity.status(HttpStatus.OK).body(answer);
    }

    @GetMapping("/document-chat")
    public ResponseEntity<String> documentChat(@RequestParam("message") String message) {

//        SearchRequest searchRequest = SearchRequest.builder()
//                .query(message)
//                .topK(3)
//                .similarityThreshold(0.5)
//                .build();
//
//        List<Document> similarDocs =  vectorStore.similaritySearch(searchRequest);
//        String similarContext = similarDocs.stream()
//                .map(Document::getText)
//                .collect(Collectors.joining(System.lineSeparator()));

        String answer = chatClient.prompt()
//                .system(promptSystemSpec ->
//                        promptSystemSpec.text(systemPromptDocumentDataTemplate)
//                        .param("documents", similarContext))
                .advisors(List.of(new SimpleLoggerAdvisor(), retrievalAugmentationAdvisor))
                .user(message)
                .call().content();

        return ResponseEntity.status(HttpStatus.OK).body(answer);
    }
}
