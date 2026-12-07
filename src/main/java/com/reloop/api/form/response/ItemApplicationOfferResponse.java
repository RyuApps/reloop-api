package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 取引申請で選択できる交換品
 *
 * @param uid 出品の公開 UID
 * @param title アイテム名
 */
public record ItemApplicationOfferResponse(
        @Schema(description = "出品のUID")
        String uid,
        @Schema(description = "アイテム名")
        String title) {
}
