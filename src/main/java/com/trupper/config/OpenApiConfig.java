package com.trupper.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI truppperApi() {
        return new OpenAPI().info(new Info()
                .title("TRUPPER API")
                .version("0.0.1")
                .description("CRUD for clients, products, orders and order details, plus AI chat."));
    }
}
