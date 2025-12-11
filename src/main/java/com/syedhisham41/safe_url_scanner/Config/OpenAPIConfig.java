package com.syedhisham41.safe_url_scanner.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenApi() {
        return new OpenAPI().info(new Info()
                .title("safe-url-scanner")
                .description(
                        "A lightweight standalone Spring Boot microservice that scans URLs for HTTP metadata, SSL certificate validity, and basic phishing indicators, producing a safety score and verdict.")
                .version("v1"));
    }
}
