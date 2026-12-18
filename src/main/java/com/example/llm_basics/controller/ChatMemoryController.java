package com.example.llm_basics.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatMemoryController {

    private ChatClient chatClient;

    public ChatMemoryController(ChatClient.Builder builder, ChatMemory chatMemory) {

        Advisor loggingAdvisor = new SimpleLoggerAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();

        this.chatClient = builder
                .defaultAdvisors(List.of(loggingAdvisor, memoryAdvisor))
                .build();
    }

    @GetMapping("/chat-memory")
    public String chatMemoryImpl(@RequestHeader("username") String username,
            @RequestParam("query") String query) {

        return chatClient
                .prompt()
                .advisors(advisorSpec ->
                        advisorSpec.param(ChatMemory.CONVERSATION_ID, username))
                .user(query)
                .call()
                .content();

    }
}
