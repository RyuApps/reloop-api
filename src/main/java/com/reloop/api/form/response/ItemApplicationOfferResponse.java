package com.reloop.api.form.response;

/**
 * 取引申請で選択できる交換品
 *
 * @param uid 出品の公開 UID
 * @param title アイテム名
 */
public record ItemApplicationOfferResponse(String uid, String title) {
}
