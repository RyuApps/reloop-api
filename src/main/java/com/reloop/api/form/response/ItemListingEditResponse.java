package com.reloop.api.form.response;

import java.time.OffsetDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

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
        @Schema(description = "アイテム名")
        String title,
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
        @Schema(description = "手渡し先の都道府県")
        String prefecture,
        @Schema(description = "手渡し先の市区町村")
        String municipality,
        @Schema(description = "受け渡しの補足")
        String handoverDetails,
        @Schema(description = "送料負担")
        String shippingFee,
        @Schema(description = "編集開始時の更新日時")
        OffsetDateTime updatedAt,
        @Schema(description = "表示順の画像")
        List<ItemListingImageResponse> images) {
}
