package com.reloop.api.form.response;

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
        String uid,
        String name,
        String area,
        String avatarUrl,
        String bio,
        long activeListingCount,
        long completedTradeCount) {
}
