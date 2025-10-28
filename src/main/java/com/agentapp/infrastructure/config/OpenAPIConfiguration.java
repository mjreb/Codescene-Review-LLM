package com.agentapp.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for API documentation.
 * Configures Swagger UI and OpenAPI specification.
 */
@Configuration
public class OpenAPIConfiguration {
    
    @Bean
    public OpenAPI agentApplicationOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Agent Application API")
                .description("REST API for Agent Application MVP implementing ReAct pattern")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Development Team")
                    .email("dev@agentapp.com")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080/api/v1")
                    .description("Development server"),
                new Server()
                    .url("https://api.agentapp.com/api/v1")
                    .description("Production server")
            ));
    }
}

