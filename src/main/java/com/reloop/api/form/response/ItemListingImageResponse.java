package com.reloop.api.form.response;

/**
 * 出品画像レスポンス
 *
 * @param uid 画像の公開 UID
 * @param url 画像の公開 URL
 */
public record ItemListingImageResponse(String uid, String url) {
}
