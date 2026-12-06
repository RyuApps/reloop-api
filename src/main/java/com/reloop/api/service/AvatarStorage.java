package com.reloop.api.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * プロフィール画像の保管
 */
@Component
@Slf4j
class AvatarStorage {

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
     * 切り抜き画像の最大辺
     */
    private static final int MAX_EDGE = 512;

    /**
     * 画像の最大バイト数
     */
    private static final long MAX_BYTES = 1024L * 1024;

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
    AvatarStorage(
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
     * プロフィール画像の置き換え
     * 新しい画像を保存し、トランザクションの結果に応じて不要な画像を削除する。
     *
     * @param uid アカウントの公開 UID
     * @param oldUrl 現在の画像 URL
     * @param image 切り抜き済みの画像
     * @return 新しい画像の URL
     */
    String replace(String uid, String oldUrl, MultipartFile image) {

        byte[] content = normalize(image);
        if (client == null) {
            throw new ApiException(ErrorCode.AVATAR_STORAGE_UNAVAILABLE);
        }

        String directory = "reloop/avatars/" + uid + "/";
        String object = directory + UUID.randomUUID() + ".jpg";
        String urlPrefix = publicUrl + "/";
        String previousObject = previousObject(oldUrl, urlPrefix, directory);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            /**
             * 不要画像の削除
             * トランザクションの結果に応じて旧画像または新規画像を削除する。
             *
             * @param status トランザクションの完了状態
             */
            @Override
            public void afterCompletion(int status) {

                if (status == STATUS_COMMITTED && previousObject != null) {
                    delete(previousObject);
                } else if (status == STATUS_ROLLED_BACK) {
                    delete(object);
                }
            }
        });

        try {
            client.putObject(request -> request.bucket(bucketName).key(object)
                    .contentType("image/jpeg").cacheControl("public, max-age=3600"), RequestBody.fromBytes(content));
        } catch (SdkException exception) {
            log.warn("プロフィール画像の保存に失敗した。", exception);
            throw new ApiException(ErrorCode.AVATAR_STORAGE_UNAVAILABLE);
        }

        return urlPrefix + object;
    }

    /**
     * 画像の正規化
     * JPEG の形式と寸法を検証し、付加情報を除いた画像に変換する。
     *
     * @param image アップロード画像
     * @return JPEG 画像
     */
    private byte[] normalize(MultipartFile image) {

        if (image.isEmpty() || image.getSize() >= MAX_BYTES) {
            throw new ApiException(ErrorCode.AVATAR_INVALID);
        }

        try (var input = image.getInputStream();
             ImageInputStream stream = ImageIO.createImageInputStream(input)) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new ApiException(ErrorCode.AVATAR_INVALID);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                if (!"JPEG".equalsIgnoreCase(reader.getFormatName())) {
                    throw new ApiException(ErrorCode.AVATAR_INVALID);
                }
                int width = reader.getWidth(0);
                if (width < 1 || width > MAX_EDGE || width != reader.getHeight(0)) {
                    throw new ApiException(ErrorCode.AVATAR_INVALID);
                }
                BufferedImage source = reader.read(0);
                BufferedImage normalized = new BufferedImage(width, width, BufferedImage.TYPE_INT_RGB);
                var graphics = normalized.createGraphics();
                try {
                    graphics.drawImage(source, 0, 0, null);
                } finally {
                    graphics.dispose();
                }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                if (!ImageIO.write(normalized, "jpeg", output)) {
                    throw new ApiException(ErrorCode.AVATAR_STORAGE_UNAVAILABLE);
                }
                return output.toByteArray();
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new ApiException(ErrorCode.AVATAR_INVALID);
        }
    }

    /**
     * 既存画像の特定
     * 現在のアカウント用に生成した画像 URL からオブジェクト名を取得する。
     *
     * @param url 現在の画像 URL
     * @param urlPrefix バケットのダウンロード URL
     * @param directory アカウントの保存先
     * @return 削除できるオブジェクト名
     */
    private String previousObject(String url, String urlPrefix, String directory) {

        String prefix = urlPrefix + directory;
        if (url == null || !url.startsWith(prefix)) {
            return null;
        }
        String filename = url.substring(prefix.length());
        return filename.matches("[0-9a-f-]{36}\\.jpg") ? directory + filename : null;
    }

    /**
     * 不要画像の削除
     * 対象オブジェクトを削除し、失敗時はログに記録する。
     *
     * @param object 削除するオブジェクト名
     */
    private void delete(String object) {

        try {
            client.deleteObject(request -> request.bucket(bucketName).key(object));
        } catch (SdkException exception) {
            log.warn("不要なプロフィール画像の削除に失敗した。", exception);
        }
    }
}
