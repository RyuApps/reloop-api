package com.reloop.api.form.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 出品者の公開プロフィールと統計
 *
 * @param uid 出品者の公開 UID
 * @param name 出品者の表示名
 * @param area 公開エリア
 * @param avatarUrl プロフィール画像の URL
 * @param bio 自己紹介
 * @param activeListingCount 公開中の出品数
 * @param completedTradeCount 出品者が当事者として完了した取引数
 */
public record SellerProfileResponse(
        @Schema(description = "出品者のUID")
        String uid,
        @Schema(description = "出品者の表示名")
        String name,
        @Schema(description = "公開エリア")
        String area,
        @Schema(description = "プロフィール画像の URL")
        String avatarUrl,
        @Schema(description = "自己紹介")
        String bio,
        @Schema(description = "公開中の出品数")
        long activeListingCount,
        @Schema(description = "出品者が当事者として完了した取引数")
        long completedTradeCount) {
}
