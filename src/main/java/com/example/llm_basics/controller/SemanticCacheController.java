package com.example.llm_basics.controller;


import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api")
public class SemanticCacheController {

    private ChatClient chatClient;
    private SemanticCacheAdvisor semanticCacheAdvisor;

    public SemanticCacheController(ChatClient.Builder builder, SemanticCacheAdvisor semanticCacheAdvisor) {
        this.semanticCacheAdvisor = semanticCacheAdvisor;
        this.chatClient = builder.build();
    }

    @GetMapping("/open-chat")
    public ResponseEntity<String> openChat(@RequestParam("message") String message) {

        String answer = chatClient.prompt()
                .advisors(semanticCacheAdvisor)
                .user(message)
                .call().content();

        return ResponseEntity.status(HttpStatus.OK).body(answer);
    }
}
