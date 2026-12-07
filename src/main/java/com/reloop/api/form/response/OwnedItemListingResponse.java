package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 自分の出品一覧レスポンス
 *
 * @param uid 出品の公開 UID
 * @param title アイテム名
 * @param category カテゴリーコード
 * @param tradeType 取引種別
 * @param area 公開エリア
 * @param status 出品状態
 * @param coverUrl メイン画像の URL
 * @param publishedAt 公開日時
 */
public record OwnedItemListingResponse(
        @Schema(description = "出品のUID")
        String uid,
        @Schema(description = "アイテム名")
        String title,
        @Schema(description = "カテゴリーコード")
        String category,
        @Schema(description = "取引種別")
        String tradeType,
        @Schema(description = "公開エリア")
        String area,
        @Schema(description = "出品状態")
        String status,
        @Schema(description = "メイン画像の URL")
        String coverUrl,
        @Schema(description = "公開日時")
        OffsetDateTime publishedAt) {
}
