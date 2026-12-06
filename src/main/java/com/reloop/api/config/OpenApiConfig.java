package com.reloop.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI の構成
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    /**
     * Firebase 認証スキーム名
     */
    public static final String FIREBASE_BEARER = "firebase";

    /**
     * API ドキュメント定義の作成
     * API の基本情報と Firebase 認証スキームを定義する。
     *
     * @return OpenAPI の定義
     */
    @Bean
    public OpenAPI reloopOpenApi() {

        return new OpenAPI()
                .info(new Info()
                        .title("ReLoop API")
                        .description("無償譲渡・物々交換のための API")
                        .version("v1"))
                .components(new Components().addSecuritySchemes(FIREBASE_BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
