package com.example.llm_basics.controller;


import com.example.llm_basics.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/ask")
    public ResponseEntity<String> askLlm(@RequestParam String query) {
        System.out.println(query);
        return ResponseEntity.status(HttpStatus.OK).body(chatService.askLlm(query));
    }
}
