package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * アイテム出品レスポンス
 *
 * @param uid 出品の公開 UID
 */
public record ItemListingResponse(
        @Schema(description = "出品のUID")
        String uid) {
}
