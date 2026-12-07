package com.reloop.api.form.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 再出品レスポンス
 *
 * @param uid 出品の公開 UID
 * @param title アイテム名
 * @param images 完了画面に表示する画像
 */
public record ItemListingRelistResponse(
        @Schema(description = "出品のUID")
        String uid,
        @Schema(description = "アイテム名")
        String title,
        @Schema(description = "完了画面に表示する画像")
        List<ItemListingImageResponse> images) {
}
