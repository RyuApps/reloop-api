package com.reloop.api.config;

import java.io.IOException;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.reloop.api.security.FirebaseAuthFilter;
import com.reloop.api.security.FirebaseTokenVerifier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Firebase 認証の構成
 */
@Configuration(proxyBeanMethods = false)
public class FirebaseAuthConfig {

    /**
     * Firebase アプリの初期化
     * 実行環境のデフォルト認証情報で対象プロジェクトに接続する。
     *
     * @param projectId Firebase プロジェクト ID
     * @return Firebase アプリ
     * @throws IOException デフォルト認証情報を読み込めない場合
     */
    @Bean(destroyMethod = "delete")
    FirebaseApp reloopFirebaseApp(@Value("${FIREBASE_PROJECT_ID}") String projectId) throws IOException {

        FirebaseOptions options = FirebaseOptions.builder()
                .setProjectId(projectId)
                .setCredentials(GoogleCredentials.getApplicationDefault())
                .build();

        return FirebaseApp.initializeApp(options, "reloop-api");
    }

    /**
     * Firebase 認証クライアントの作成
     * ReLoop の Firebase プロジェクト用の認証クライアントを返す。
     *
     * @param firebaseApp Firebase アプリ
     * @return Firebase 認証クライアント
     */
    @Bean
    FirebaseAuth firebaseAuth(FirebaseApp firebaseApp) {

        return FirebaseAuth.getInstance(firebaseApp);
    }

    /**
     * 認証フィルターの作成
     * 認証エラーを共通例外処理に渡すフィルターを登録する。
     *
     * @param tokenVerifier Firebase ID トークン検証
     * @param exceptionResolver API 例外リゾルバー
     * @return Firebase 認証フィルター
     */
    @Bean
    FirebaseAuthFilter firebaseAuthFilter(
            FirebaseTokenVerifier tokenVerifier,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {

        return new FirebaseAuthFilter(tokenVerifier, exceptionResolver);
    }
}
