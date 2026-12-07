package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 出品画像レスポンス
 *
 * @param uid 画像の公開 UID
 * @param url 画像の公開 URL
 */
public record ItemListingImageResponse(
        @Schema(description = "画像のUID")
        String uid,
        @Schema(description = "画像の公開 URL")
        String url) {
}
