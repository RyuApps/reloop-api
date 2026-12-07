package com.reloop.api.form.response;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 公開アイテムの詳細情報
 *
 * @param uid 出品の公開 UID
 * @param title アイテム名
 * @param area 公開エリア
 * @param category カテゴリーコード
 * @param condition アイテムの状態
 * @param description アイテムの説明
 * @param tradeType 取引種別
 * @param exchangePreference 交換希望
 * @param handoverMethod 受け渡し方法
 * @param handoverDetails 受け渡しの補足
 * @param shippingFee 送料負担
 * @param sellerUid 出品者の公開 UID
 * @param sellerName 出品者の表示名
 * @param sellerArea 出品者の公開エリア
 * @param sellerActiveListingCount 出品者の公開中の出品数
 * @param sellerCompletedTradeCount 出品者が当事者として完了した取引の件数
 * @param sellerAvatarUrl 出品者のプロフィール画像
 * @param publishedAt 公開日時
 * @param viewCount 出品者本人を除く詳細画面の閲覧数
 * @param favoriteCount 現在のお気に入り登録数
 * @param ownListing 閲覧者本人の出品かどうか
 * @param published 公開中のアイテムかどうか
 * @param canContactSeller 出品者に問い合わせできるかどうか
 * @param images 表示順の画像
 */
public record PublishedItemDetailResponse(
        String uid,
        String title,
        String area,
        String category,
        String condition,
        String description,
        String tradeType,
        String exchangePreference,
        String handoverMethod,
        String handoverDetails,
        String shippingFee,
        String sellerUid,
        String sellerName,
        String sellerArea,
        long sellerActiveListingCount,
        long sellerCompletedTradeCount,
        String sellerAvatarUrl,
        OffsetDateTime publishedAt,
        long viewCount,
        long favoriteCount,
        boolean ownListing,
        boolean published,
        boolean canContactSeller,
        List<ItemListingImageResponse> images) {
}
