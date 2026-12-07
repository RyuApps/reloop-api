package com.reloop.api.form.response;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公開アイテムの一覧情報
 *
 * @param uid 出品の公開 UID
 * @param title アイテム名
 * @param category カテゴリーコード
 * @param area 公開エリア
 * @param tradeType 取引種別
 * @param coverUrl メイン画像の URL
 * @param sellerName 出品者の表示名
 * @param sellerAvatarUrl 出品者のプロフィール画像
 * @param publishedAt 公開日時
 */
public record PublishedItemResponse(
        @Schema(description = "出品のUID")
        String uid,
        @Schema(description = "アイテム名")
        String title,
        @Schema(description = "カテゴリーコード")
        String category,
        @Schema(description = "公開エリア")
        String area,
        @Schema(description = "取引種別")
        String tradeType,
        @Schema(description = "メイン画像の URL")
        String coverUrl,
        @Schema(description = "出品者の表示名")
        String sellerName,
        @Schema(description = "出品者のプロフィール画像")
        String sellerAvatarUrl,
        @Schema(description = "公開日時")
        OffsetDateTime publishedAt) {
}
