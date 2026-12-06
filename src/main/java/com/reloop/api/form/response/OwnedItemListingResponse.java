package com.reloop.api.form.response;

import java.time.OffsetDateTime;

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
        String uid,
        String title,
        String category,
        String tradeType,
        String area,
        String status,
        String coverUrl,
        OffsetDateTime publishedAt) {
}
