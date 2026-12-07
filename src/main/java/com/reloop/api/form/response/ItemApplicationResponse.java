package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * アイテムの取引申請結果
 *
 * @param uid 申請の公開 UID
 * @param status 申請状態
 */
public record ItemApplicationResponse(
        @Schema(description = "申請のUID")
        String uid,
        @Schema(description = "申請状態")
        String status) {
}
