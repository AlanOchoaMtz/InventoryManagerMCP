package com.trupper.config;

import com.trupper.mcp.McpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {

    /** Registered automatically on the MCP server by the Spring AI starter. */
    @Bean
    ToolCallbackProvider mcpToolProvider(McpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
