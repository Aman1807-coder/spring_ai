package com.example.llm_basics.controller;


import com.example.llm_basics.model.CountryCities;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api")
public class StructuredOutputController {

    private ChatClient chatClient;

    public StructuredOutputController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/chat-bean")
    public ResponseEntity<CountryCities> chatBean(@RequestParam("query") String query) {

        CountryCities countryCities = chatClient
                .prompt()
                .user(query)
                .call()
                .entity(CountryCities.class);

        return ResponseEntity.status(HttpStatus.OK).body(countryCities);
    }

    @GetMapping("/chat-list")
    public ResponseEntity<List<String>> chatList(@RequestParam("query") String query) {

        List<String> cities = chatClient
                .prompt()
                .user(query)
                .call()
                .entity(new ListOutputConverter());

        return ResponseEntity.status(HttpStatus.OK).body(cities);
    }

    @GetMapping("/chat-map")
    public ResponseEntity<Map<String, Object>> chatMap(@RequestParam("query") String query) {

        Map<String, Object> countryCities = chatClient
                .prompt()
                .user(query)
                .call()
                .entity(new MapOutputConverter());

        return ResponseEntity.status(HttpStatus.OK).body(countryCities);
    }
}
