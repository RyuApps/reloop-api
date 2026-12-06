package com.reloop.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    public OpenAPI reloopOpenApi() {
        return new OpenAPI().info(new Info()
                .title("ReLoop API")
                .description("無償譲渡・物々交換のための API")
                .version("v1"));
    }
}
