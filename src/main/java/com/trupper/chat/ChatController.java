package com.trupper.chat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    public record ChatRequest(@NotBlank String conversationId, @NotBlank String message) {}

    public record ChatResponse(String conversationId, String reply) {}

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping
    ChatResponse chat(@Valid @RequestBody ChatRequest r) {
        String reply = chatClient.prompt()
                .user(r.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, r.conversationId()))
                .call()
                .content();
        return new ChatResponse(r.conversationId(), reply);
    }
}
