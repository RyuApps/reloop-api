package com.reloop.api.form.response;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 出品編集レスポンス
 *
 * @param title アイテム名
 * @param category カテゴリーコード
 * @param condition アイテムの状態
 * @param description アイテムの説明
 * @param tradeType 取引種別
 * @param exchangePreference 交換希望
 * @param handoverMethod 受け渡し方法
 * @param prefecture 手渡し先の都道府県
 * @param municipality 手渡し先の市区町村
 * @param handoverDetails 受け渡しの補足
 * @param shippingFee 送料負担
 * @param updatedAt 編集開始時の更新日時
 * @param images 表示順の画像
 */
public record ItemListingEditResponse(
        String title,
        String category,
        String condition,
        String description,
        String tradeType,
        String exchangePreference,
        String handoverMethod,
        String prefecture,
        String municipality,
        String handoverDetails,
        String shippingFee,
        OffsetDateTime updatedAt,
        List<ItemListingImageResponse> images) {
}
