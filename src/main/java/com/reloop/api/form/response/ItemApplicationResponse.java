package com.reloop.api.form.response;

/**
 * アイテムの取引申請結果
 *
 * @param uid 申請の公開 UID
 * @param status 申請状態
 */
public record ItemApplicationResponse(String uid, String status) {
}
