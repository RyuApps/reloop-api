package com.reloop.api.form.response;

import java.time.OffsetDateTime;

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
        String uid,
        String title,
        String category,
        String area,
        String tradeType,
        String coverUrl,
        String sellerName,
        String sellerAvatarUrl,
        OffsetDateTime publishedAt) {
}
