package com.example.llm_basics.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private ChatClient chatClient;

    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String askLlm(String query) {
        return chatClient
                .prompt(query)
                .call()
                .content();
    }
}
