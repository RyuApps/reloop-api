package com.reloop.api.service;

import java.util.UUID;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;

/**
 * プロフィール画像の保管
 */
@Component
@Slf4j
@RequiredArgsConstructor
class AvatarStorage {

    /**
     * R2 オブジェクト保管
     */
    private final R2ObjectStorage storage;

    /**
     * 切り抜き画像の最大辺
     */
    private static final int MAX_EDGE = 512;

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

        byte[] content = JpegImages.normalize(image, MAX_EDGE, true, ErrorCode.AVATAR_INVALID);
        String directory = "avatars/" + uid + "/";
        String object = directory + UUID.randomUUID() + ".jpg";
        String urlPrefix = storage.url("");
        String currentObject = previousObject(oldUrl, urlPrefix, directory);
        String previousObject = currentObject != null
                ? currentObject
                : previousObject(oldUrl, urlPrefix, "reloop/" + directory);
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
                    storage.delete(previousObject);
                } else if (status == STATUS_ROLLED_BACK) {
                    storage.delete(object);
                }
            }
        });

        try {
            storage.putJpeg(object, content);
        } catch (SdkException exception) {
            log.warn("プロフィール画像の保存に失敗した。", exception);
            throw new ApiException(ErrorCode.AVATAR_STORAGE_UNAVAILABLE);
        }

        return urlPrefix + object;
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

}
