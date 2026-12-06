package com.reloop.api.service;

import java.net.URI;
import java.time.Duration;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * R2 オブジェクト保管
 */
@Component
@Slf4j
class R2ObjectStorage {

    /**
     * R2 の S3 互換クライアント
     */
    private final S3Client client;

    /**
     * 画像用バケット名
     */
    private final String bucketName;

    /**
     * 画像の公開 URL プレフィックス
     */
    private final String publicUrl;

    /**
     * 画像保管の構成
     * 実行環境の設定から R2 クライアントを作成する。
     *
     * @param endpoint R2 の S3 API エンドポイント
     * @param bucketName 画像用バケット名
     * @param publicUrl 画像配信用の公開 URL
     * @param accessKeyId R2 アクセスキー ID
     * @param secretAccessKey R2 シークレットアクセスキー
     */
    R2ObjectStorage(
            @Value("${R2_ENDPOINT:}") String endpoint,
            @Value("${R2_BUCKET_NAME:}") String bucketName,
            @Value("${R2_PUBLIC_URL:}") String publicUrl,
            @Value("${R2_ACCESS_KEY_ID:}") String accessKeyId,
            @Value("${R2_SECRET_ACCESS_KEY:}") String secretAccessKey) {

        this.bucketName = bucketName;
        this.publicUrl = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
        if (endpoint.isBlank() || bucketName.isBlank() || publicUrl.isBlank()
                || accessKeyId.isBlank() || secretAccessKey.isBlank()) {
            this.client = null;
            return;
        }

        this.client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
                .forcePathStyle(true)
                .overrideConfiguration(config -> config
                        .apiCallTimeout(Duration.ofSeconds(8))
                        .apiCallAttemptTimeout(Duration.ofSeconds(4)))
                .build();
    }

    /**
     * ストレージクライアントの終了
     * アプリケーションの終了時にクライアントを閉じる。
     */
    @PreDestroy
    void close() {

        if (client != null) {
            client.close();
        }
    }

    /**
     * 公開 URL の作成
     * オブジェクトキーに対応する配信用 URL を返す。
     *
     * @param key オブジェクトキー
     * @return 配信用 URL
     */
    String url(String key) {

        return publicUrl + "/" + key;
    }

    /**
     * JPEG の保存
     * 新しいキーに JPEG 画像をアップロードする。
     *
     * @param key オブジェクトキー
     * @param content JPEG 画像
     */
    void putJpeg(String key, byte[] content) {

        if (client == null) {
            throw SdkException.builder().message("R2 の設定がありません。").build();
        }
        client.putObject(request -> request.bucket(bucketName).key(key)
                .contentType("image/jpeg").cacheControl("public, max-age=3600"), RequestBody.fromBytes(content));
    }

    /**
     * 不要画像の削除
     * 対象を削除し、失敗時はログに記録する。
     *
     * @param key オブジェクトキー
     */
    void delete(String key) {

        if (client == null) {
            return;
        }
        try {
            client.deleteObject(request -> request.bucket(bucketName).key(key));
        } catch (SdkException exception) {
            log.warn("不要な画像の削除に失敗した。", exception);
        }
    }
}
