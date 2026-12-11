package com.helpdesk.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI helpdeskOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IT Helpdesk & Ticket Management API")
                        .version("1.0.0")
                        .description("RESTful backend service built with Java 17 & Spring Boot 3 for managing internal IT support tickets, agent assignments, comment threads, and operational metrics."));
    }
}
