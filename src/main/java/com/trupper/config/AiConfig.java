package com.trupper.config;

import com.trupper.mcp.McpTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    /** Chat client for whichever provider is selected by spring.ai.model.chat; it can call the same tools as the MCP server. */
    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory, McpTools tools) {
        return builder
                .defaultSystem("You are an assistant for managing clients, products and orders. "
                        + "Use the available tools to look up and change data; never invent records. "
                        + "Search before creating to avoid duplicates, and ask for confirmation before deleting anything.")
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(tools)
                .build();
    }
}
