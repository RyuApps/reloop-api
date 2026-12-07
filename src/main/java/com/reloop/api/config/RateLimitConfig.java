package com.reloop.api.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * API 利用制限の MVC 設定
 */
@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
public class RateLimitConfig implements WebMvcConfigurer {

    /** API 利用頻度の制御 */
    private final RateLimitInterceptor rateLimitInterceptor;

    /**
     * 利用制限の登録
     * API のハンドラーに利用制限を適用する。
     *
     * @param registry インターセプターの登録先
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(rateLimitInterceptor).addPathPatterns("/api/**");
    }

    /**
     * マルチパートの遅延解析
     * インターセプターで利用制限を確認してからアップロード内容を解析する。
     *
     * @return 遅延解析を有効にしたリゾルバー
     */
    @Bean
    public StandardServletMultipartResolver multipartResolver() {

        StandardServletMultipartResolver resolver = new StandardServletMultipartResolver();
        resolver.setResolveLazily(true);
        return resolver;
    }
}
