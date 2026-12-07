package com.reloop.api.form.response;

import java.time.OffsetDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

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
        @Schema(description = "出品のUID")
        String uid,
        @Schema(description = "アイテム名")
        String title,
        @Schema(description = "公開エリア")
        String area,
        @Schema(description = "カテゴリーコード")
        String category,
        @Schema(description = "アイテムの状態")
        String condition,
        @Schema(description = "アイテムの説明")
        String description,
        @Schema(description = "取引種別")
        String tradeType,
        @Schema(description = "交換希望")
        String exchangePreference,
        @Schema(description = "受け渡し方法")
        String handoverMethod,
        @Schema(description = "受け渡しの補足")
        String handoverDetails,
        @Schema(description = "送料負担")
        String shippingFee,
        @Schema(description = "出品者のUID")
        String sellerUid,
        @Schema(description = "出品者の表示名")
        String sellerName,
        @Schema(description = "出品者の公開エリア")
        String sellerArea,
        @Schema(description = "出品者の公開中の出品数")
        long sellerActiveListingCount,
        @Schema(description = "出品者が当事者として完了した取引の件数")
        long sellerCompletedTradeCount,
        @Schema(description = "出品者のプロフィール画像")
        String sellerAvatarUrl,
        @Schema(description = "公開日時")
        OffsetDateTime publishedAt,
        @Schema(description = "出品者本人を除く詳細画面の閲覧数")
        long viewCount,
        @Schema(description = "現在のお気に入り登録数")
        long favoriteCount,
        @Schema(description = "閲覧者本人の出品かどうか")
        boolean ownListing,
        @Schema(description = "公開中のアイテムかどうか")
        boolean published,
        @Schema(description = "出品者に問い合わせできるかどうか")
        boolean canContactSeller,
        @Schema(description = "表示順の画像")
        List<ItemListingImageResponse> images) {
}
