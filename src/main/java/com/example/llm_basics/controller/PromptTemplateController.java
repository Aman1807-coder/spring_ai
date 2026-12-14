package com.example.llm_basics.controller;


import com.example.llm_basics.advisros.MyCustomAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PromptTemplateController {

    private final ChatClient chatClient;

    public PromptTemplateController(ChatClient.Builder builder) {

        var options = OpenAiChatOptions.builder()
                        .temperature(0.7)
                        .frequencyPenalty(0.5)
                        .presencePenalty(0.2)
                        .topP(1.0);

        this.chatClient = builder
                .defaultSystem("""
                        You are a professional customer service assistant which helps drafting email
                        responses to improve the productivity of the customer support team
                        """)
//                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultOptions(options)
                .build();
    }

    @Value("classpath:/promptTemplates/userPromptTemplate.st")
    Resource userPromptTemplate;

    @GetMapping("/email")
    public String emailResponse(@RequestParam("customerName") String customerName,
                                    @RequestParam("customerMessage") String customerMessage) {
        return chatClient
                .prompt()
                .advisors(new MyCustomAdvisor())
                .user(promptTemplateSpec ->
                        promptTemplateSpec.text(userPromptTemplate)
                                .param("customerName", customerName)
                                .param("customerMessage", customerMessage))
                .call().content();

    }
}
