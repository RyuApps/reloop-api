package com.reloop.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ComposedSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;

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
                        .version("v1")
                        .contact(new Contact().name("Ryu Eito")))
                .components(new Components().addSecuritySchemes(FIREBASE_BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }

    /**
     * 参照フィールドの説明
     * OpenAPI 3.0 の参照スキーマを合成し、項目の説明を参照の外側に配置する。
     *
     * @return 出品リクエストのスキーマ補正
     */
    @Bean
    public GlobalOpenApiCustomizer listingFieldDescriptions() {

        return api -> {
            if (api.getComponents() != null && api.getComponents().getSchemas() != null) {
                describeReference(api.getComponents().getSchemas().get("ItemListingUpdateRequest"),
                        "listing", "更新する出品内容");
            }
            var items = api.getPaths().get("/api/items");
            if (items != null && items.getPost() != null) {
                describeReference(items.getPost().getRequestBody().getContent()
                        .get(MediaType.MULTIPART_FORM_DATA_VALUE).getSchema(), "listing", "出品内容の JSON");
            }
            var ownedItem = api.getPaths().get("/api/items/mine/{uid}");
            if (ownedItem != null && ownedItem.getPut() != null) {
                describeReference(ownedItem.getPut().getRequestBody().getContent()
                        .get(MediaType.MULTIPART_FORM_DATA_VALUE).getSchema(), "update", "更新内容の JSON");
            }
        };
    }

    /**
     * 参照フィールドの合成
     * 元の参照型を維持したまま、親スキーマに説明を加える。
     *
     * @param parent フィールドを含むスキーマ
     * @param name フィールド名
     * @param description フィールドの説明
     */
    private void describeReference(Schema<?> parent, String name, String description) {

        if (parent == null || parent.getProperties() == null) {
            return;
        }

        Schema<?> property = parent.getProperties().get(name);
        if (property != null && property.get$ref() != null) {
            parent.addProperty(name, new ComposedSchema().addAllOfItem(property).description(description));
        }
    }
}
