package com.example.llm_basics.advisros;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

public class MyCustomAdvisor implements CallAdvisor {

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {

        // Before LLM call
        System.out.println("Request Prompt: " + chatClientRequest.prompt());
        System.out.println("Request context: " + chatClientRequest.context());

        // Continue to the next Advisor
        ChatClientResponse response =
                callAdvisorChain.nextCall(chatClientRequest);

        // After LLM call
        System.out.println("Response : " + response.chatResponse());
        System.out.println("Response : " + response.context());

        return response;
    }

    @Override
    public String getName() {
        return "MyCustomAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
